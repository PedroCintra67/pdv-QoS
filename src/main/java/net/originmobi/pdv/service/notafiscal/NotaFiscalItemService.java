package net.originmobi.pdv.service.notafiscal;

import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import net.originmobi.pdv.enumerado.EntradaSaida;
import net.originmobi.pdv.enumerado.notafiscal.NotaFiscalTipo;
import net.originmobi.pdv.enumerado.produto.ProdutoSubstTributaria;
import net.originmobi.pdv.model.NotaFiscal;
import net.originmobi.pdv.model.NotaFiscalItem;
import net.originmobi.pdv.model.NotaFiscalItemImposto;
import net.originmobi.pdv.model.Produto;
import net.originmobi.pdv.model.TributacaoRegra;
import net.originmobi.pdv.repository.notafiscal.NotaFiscalItemRepository;
import net.originmobi.pdv.service.ProdutoService;

@Service
public class NotaFiscalItemService {

	private static final Logger LOGGER = LoggerFactory.getLogger(NotaFiscalItemService.class);

	private final NotaFiscalItemRepository itemServer;
	private final NotaFiscalItemImpostoService impostos;
	private final NotaFiscalTotaisServer totais;
	private final ProdutoService produtos;
	private final NotaFiscalService notas;

	public NotaFiscalItemService(NotaFiscalItemRepository itemServer, NotaFiscalItemImpostoService impostos,
			NotaFiscalTotaisServer totais, ProdutoService produtos, NotaFiscalService notas) {
		this.itemServer = itemServer;
		this.impostos = impostos;
		this.totais = totais;
		this.produtos = produtos;
		this.notas = notas;
	}

	@Transactional(readOnly = false, propagation = Propagation.REQUIRED)
	public String insere(Long prod, Long codnota, int qtd, NotaFiscalTipo tipo) {
		Optional<Produto> produtoEncontrado = produtos.buscaProduto(prod);
		Optional<NotaFiscal> notaEncontrada = notas.busca(codnota);
		Produto produto = produtoEncontrado
				.orElseThrow(() -> new IllegalArgumentException("Nenhum produto encontrado, favor verifique"));
		verificaRegraDeTributacao(tipo, produto);
		NotaFiscal nota = notaEncontrada
				.orElseThrow(() -> new IllegalArgumentException("Nota fiscal não encontrada, favor verifique"));
		if (qtd <= 0)
			throw new IllegalArgumentException("Quantidade inválida, informe um valor maior que zero");

		Double preco = produto.getValor_venda();
		if (preco == null || !Double.isFinite(preco) || preco < 0)
			throw new IllegalArgumentException("Preço do produto inválido, favor verifique");

		NotaFiscalItem existente = encontraItem(nota, prod);
		int quantidade = quantidadeResultante(qtd, existente);
		Long codImposto = existente == null ? null : existente.getImpostos().getCodigo();
		Double vlTotal = preco * quantidade;
		// A origem permanece definida pela primeira entrada da tributação.
		char origem = produto.getTributacao().getRegra().get(0).getCst_csosn().getCst_csosn().charAt(0);
		TributacaoRegra regra = selecionaRegra(produto, nota);
		NotaFiscalItemImposto imposto = impostos.calcula(codImposto, vlTotal, regra, origem,
				produto.getModBcIcms().getTipo());
		NotaFiscalItem item = new NotaFiscalItem(prod, quantidade, vlTotal, produto.getUnidade(), quantidade,
				preco, nota, imposto, regra.getCfop().getCfop());
		if (existente != null)
			item.setCodigo(existente.getCodigo());

		try {
			itemServer.save(item);
		} catch (Exception e) {
			LOGGER.error("Erro ao salvar item na nota", e);
			throw new IllegalStateException("Erro ao salvar item na nota, chame o suporte", e);
		}
		totais.atualiza(nota.getCodigo(), nota.getTotais());
		return "ok";
	}

	private NotaFiscalItem encontraItem(NotaFiscal nota, Long produto) {
		NotaFiscalItem encontrado = null;
		for (NotaFiscalItem item : nota.getItens()) {
			if (item.getCodProd().equals(produto))
				encontrado = item;
		}
		return encontrado;
	}

	private int quantidadeResultante(int quantidade, NotaFiscalItem existente) {
		if (existente == null)
			return quantidade;
		try {
			return Math.addExact(quantidade, existente.getQtd());
		} catch (ArithmeticException e) {
			throw new IllegalArgumentException("Quantidade do item excede o limite permitido", e);
		}
	}

	private TributacaoRegra selecionaRegra(Produto produto, NotaFiscal nota) {
		String uf = nota.getDestinatario().getEndereco().getCidade().getEstado().getSigla();
		TributacaoRegra selecionada = null;
		for (TributacaoRegra regra : produto.getTributacao().getRegra()) {
			if (regra.getUf().getSigla().equals(uf) && regra.getTipo().name().equals(nota.getTipo().name()))
				selecionada = regra;
		}
		if (selecionada == null)
			throw new IllegalArgumentException("Nenhuma regra de tributação cadastrada para a UF do destinatário");
		return selecionada;
	}

	@Transactional(readOnly = false, propagation = Propagation.REQUIRED)
	public void remove(Long notaitem, Long codnota) {
		try {
			itemServer.deleteById(notaitem);
		} catch (Exception e) {
			LOGGER.error("Erro ao tentar remover o item da nota", e);
			throw new IllegalStateException("Erro ao tentar remover o item da nota, chame o suporte", e);
		}
		NotaFiscal nota = notas.busca(codnota)
				.orElseThrow(() -> new IllegalArgumentException("Nota fiscal não encontrada, favor verifique"));
		totais.atualiza(codnota, nota.getTotais());
	}

	private void verificaRegraDeTributacao(NotaFiscalTipo tipo, Produto produto) {
		if (produto.getTributacao() == null)
			throw new IllegalArgumentException("Produto sem tributação, favor verifique");
		if (vazio(produto.getNcm()))
			throw new IllegalArgumentException("Produto sem código NCM, favor verifique");
		if (produto.getSubtributaria() == null)
			throw new IllegalArgumentException("Produto sem indicação de substituição tributária, favor verifique");
		if (produto.getSubtributaria() == ProdutoSubstTributaria.SIM && vazio(produto.getCest()))
			throw new IllegalArgumentException("Produto de substituição tributária sem código CEST, favor verifique");
		if (vazio(produto.getUnidade()))
			throw new IllegalArgumentException("Produto sem unidade, favor verifique");
		List<TributacaoRegra> regras = produto.getTributacao().getRegra();
		if (regras == null)
			throw new IllegalArgumentException("Tributação sem regras, favor verifique");
		EntradaSaida esperado = tipo.equals(NotaFiscalTipo.SAIDA) ? EntradaSaida.SAIDA : EntradaSaida.ENTRADA;
		if (regras.stream().noneMatch(regra -> regra.getTipo() == esperado)) {
			String mensagem = esperado == EntradaSaida.SAIDA ? "Tributação sem regra de saída, verifique"
					: "Tributação sem regra de entrada, verifique";
			throw new IllegalArgumentException(mensagem);
		}
	}

	private boolean vazio(String valor) {
		return valor == null || valor.trim().isEmpty();
	}

	public List<Object> buscaItensNota(Long codigo) {
		return itemServer.findByNotaFiscalCodigoEquals(codigo);
	}
}
