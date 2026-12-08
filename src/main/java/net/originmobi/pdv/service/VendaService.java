package net.originmobi.pdv.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import net.originmobi.pdv.utilitarios.DataAtual;
import net.originmobi.pdv.controller.TituloService;
import net.originmobi.pdv.enumerado.EntradaSaida;
import net.originmobi.pdv.enumerado.TituloTipo;
import net.originmobi.pdv.enumerado.VendaSituacao;
import net.originmobi.pdv.enumerado.caixa.EstiloLancamento;
import net.originmobi.pdv.enumerado.caixa.TipoLancamento;
import net.originmobi.pdv.filter.VendaFilter;
import net.originmobi.pdv.model.Caixa;
import net.originmobi.pdv.model.CaixaLancamento;
import net.originmobi.pdv.model.PagamentoTipo;
import net.originmobi.pdv.model.Receber;
import net.originmobi.pdv.model.Titulo;
import net.originmobi.pdv.model.Usuario;
import net.originmobi.pdv.model.Venda;
import net.originmobi.pdv.model.VendaProduto;
import net.originmobi.pdv.repository.VendaRepository;
import net.originmobi.pdv.service.cartao.CartaoLancamentoService;
import net.originmobi.pdv.singleton.Aplicacao;

@Service
public class VendaService {

	private static final Logger LOGGER = LoggerFactory.getLogger(VendaService.class);

	private final VendaRepository vendas;
	private final UsuarioService usuarios;
	private final VendaProdutoService vendaProdutos;
	private final PagamentoTipoService formaPagamentos;
	private final CaixaService caixas;
	private final ReceberService receberServ;
	private final ParcelaService parcelas;
	private final CaixaLancamentoService lancamentos;
	private final TituloService tituloService;
	private final CartaoLancamentoService cartaoLancamento;
	private final ProdutoService produtos;

	public VendaService(VendaRepository vendas, UsuarioService usuarios, VendaProdutoService vendaProdutos,
			PagamentoTipoService formaPagamentos, CaixaService caixas, ReceberService receberServ,
			ParcelaService parcelas, CaixaLancamentoService lancamentos, TituloService tituloService,
			CartaoLancamentoService cartaoLancamento, ProdutoService produtos) {
		this.vendas = vendas;
		this.usuarios = usuarios;
		this.vendaProdutos = vendaProdutos;
		this.formaPagamentos = formaPagamentos;
		this.caixas = caixas;
		this.receberServ = receberServ;
		this.parcelas = parcelas;
		this.lancamentos = lancamentos;
		this.tituloService = tituloService;
		this.cartaoLancamento = cartaoLancamento;
		this.produtos = produtos;
	}

	public Long abreVenda(Venda venda) {
		if (venda.getCodigo() == null) {
			Aplicacao aplicacao = Aplicacao.getInstancia();
			Usuario usuario = usuarios.buscaUsuario(aplicacao.getUsuarioAtual());

			venda.setData_cadastro(DataAtual.instanteSql(Instant.now()));
			venda.setSituacao(VendaSituacao.ABERTA);
			venda.setUsuario(usuario);
			venda.setValor_produtos(0.00);

			try {
				vendas.save(venda);
			} catch (Exception e) {
				LOGGER.warn("Falha ao atualizar os dados da venda", e);
			}

		} else {

			try {
				vendas.updateDadosVenda(venda.getPessoa(), venda.getObservacao(), venda.getCodigo());
			} catch (Exception e) {
				LOGGER.warn("Falha ao atualizar os dados da venda", e);
			}

		}

		return venda.getCodigo();
	}

	public Page<Venda> busca(VendaFilter filter, String situacao, Pageable pageable) {

		VendaSituacao situacaoVenda = situacao.equals("ABERTA") ? VendaSituacao.ABERTA : VendaSituacao.FECHADA;

		if (filter.getCodigo() != null)
			return vendas.findByCodigoIn(filter.getCodigo(), pageable);
		else
			return vendas.findBySituacaoEquals(situacaoVenda, pageable);
	}

	public String addProduto(Long codVen, Long codPro, Double vlBalanca) {
		String vendaSituacao = vendas.verificaSituacao(codVen);

		if (vendaSituacao.equals(VendaSituacao.ABERTA.toString())) {
			VendaProduto vendaProduto = null;

			vendaProduto = new VendaProduto(codPro, codVen, vlBalanca);

			try {
				vendaProdutos.salvar(vendaProduto);
			} catch (Exception e) {
				LOGGER.warn("Falha ao atualizar os itens da venda", e);
			}

		} else {
			return "Venda fechada";
		}

		return "ok";
	}

	public String removeProduto(Long posicaoProd, Long codVenda) {
		try {
			Venda venda = vendas.findByCodigoEquals(codVenda);
			if (venda.getSituacao().equals(VendaSituacao.ABERTA))
				vendaProdutos.removeProduto(posicaoProd);
			else
				return "Venda fechada";
		} catch (Exception e) {
			LOGGER.warn("Falha ao atualizar os itens da venda", e);
		}

		return "ok";
	}

	public List<Venda> lista() {
		return vendas.findAll();
	}

	@Transactional(readOnly = false, propagation = Propagation.REQUIRED)
	public String fechaVenda(Long venda, Long pagamentotipo, Double vlprodutos, Double desconto, Double acrescimo,
			String[] vlParcelas, String[] titulos) {

		if (!vendaIsAberta(venda))
			throw new IllegalStateException("venda fechada");

		if (vlprodutos <= 0)
			throw new IllegalArgumentException("Venda sem valor, verifique");

		PagamentoTipo formaPagamento = formaPagamentos.busca(pagamentotipo);
		String[] formaPagar = formaPagamento.getFormaPagamento().replace("/", " ").split(" ");
		if (vlParcelas.length != formaPagar.length || titulos.length != formaPagar.length)
			throw new IllegalArgumentException("Quantidade de parcelas ou títulos incompatível com a forma de pagamento");

		double total = (vlprodutos + acrescimo) - desconto;
		int sequencia = 1;

		Venda dadosVenda = vendas.findByCodigoEquals(venda);
		dadosVenda.setPagamentotipo(formaPagamento);
		Receber receber = new Receber("Recebimento referente a venda " + venda, total, dadosVenda.getPessoa(),
				DataAtual.instanteSql(Instant.now()), dadosVenda);
		try {
			receberServ.cadastrar(receber);
		} catch (Exception e) {
			throw falhaFechamento(e);
		}

		double descontoParcela = desconto / vlParcelas.length;
		double acrescimoParcela = acrescimo / vlParcelas.length;

		for (int i = 0; i < formaPagar.length; i++) {
			Optional<Titulo> titulo = tituloService.busca(Long.decode(titulos[i]));
			if ("00".equals(formaPagar[i])) {
				lancaParcelaAVista(titulo, vlprodutos, vlParcelas, i, acrescimoParcela, descontoParcela);
			} else {
				if (dadosVenda.getPessoa() == null)
					throw new IllegalStateException("Venda sem cliente, verifique");

				lancaParcelaAPrazo(vlParcelas[i], formaPagar[i], sequencia, receber, acrescimoParcela, descontoParcela);
				sequencia++;
			}
		}

		try {
			vendas.fechaVenda(venda, VendaSituacao.FECHADA, total, desconto, acrescimo,
					DataAtual.instanteSql(Instant.now()), formaPagamento);
		} catch (Exception e) {
			throw falhaFechamento(e);
		}

		produtos.movimentaEstoque(venda, EntradaSaida.SAIDA);
		return "Venda finalizada com sucesso";
	}

	private void lancaParcelaAVista(Optional<Titulo> titulo, Double totalProdutos, String[] valores, int indice,
			double acrescimo, double desconto) {
		String sigla = titulo.orElseThrow(() -> new IllegalArgumentException("Título inválido para venda à vista"))
				.getTipo().getSigla();
		if (TituloTipo.DIN.toString().equals(sigla)) {
			if (!caixas.caixaIsAberto())
				throw new IllegalStateException("nenhum caixa aberto");

			avistaDinheiro(totalProdutos, valores, indice, acrescimo, desconto);
		} else if (TituloTipo.CARTDEB.toString().equals(sigla) || TituloTipo.CARTCRED.toString().equals(sigla)) {
			cartaoLancamento.lancamento(Double.valueOf(valores[indice]), titulo);
		} else {
			throw new IllegalArgumentException("Título inválido para venda à vista");
		}
	}

	private void lancaParcelaAPrazo(String valor, String dias, int sequencia, Receber receber, double acrescimo,
			double desconto) {
		if (valor.isEmpty())
			throw new IllegalArgumentException("valor de recebimento invalido");

		try {
			double valorParcela = (Double.parseDouble(valor) + acrescimo) - desconto;
			parcelas.gerarParcela(valorParcela, 0.00, 0.00, 0.0, valorParcela, receber, 0, sequencia,
					DataAtual.instanteSql(Instant.now()),
					DataAtual.vencimentoSql(LocalDate.now(ZoneId.systemDefault()).plusDays(Integer.parseInt(dias))));
		} catch (Exception e) {
			throw falhaFechamento(e);
		}
	}

	private void avistaDinheiro(Double totalProdutos, String[] valores, int indice, double acrescimo, double desconto) {
		if (valores[indice].isEmpty())
			throw new IllegalArgumentException("Parcela sem valor, verifique");

		BigDecimal totalParcelas = BigDecimal.ZERO;
		for (String valor : valores)
			totalParcelas = totalParcelas.add(new BigDecimal(valor));

		if (totalParcelas.setScale(2, RoundingMode.HALF_UP)
				.compareTo(BigDecimal.valueOf(totalProdutos).setScale(2, RoundingMode.HALF_UP)) != 0)
			throw new IllegalArgumentException("Valor das parcelas diferente do valor total de produtos, verifique");

		Caixa caixa = caixas.caixaAberto().orElseThrow(() -> new IllegalStateException("nenhum caixa aberto"));
		Usuario usuario = usuarios.buscaUsuario(Aplicacao.getInstancia().getUsuarioAtual());
		double valorParcela = (Double.parseDouble(valores[indice]) + acrescimo) - desconto;
		CaixaLancamento lancamento = new CaixaLancamento("Recebimento de venda á vista", valorParcela,
				TipoLancamento.RECEBIMENTO, EstiloLancamento.ENTRADA, caixa, usuario);
		try {
			lancamentos.lancamento(lancamento);
		} catch (Exception e) {
			throw falhaFechamento(e);
		}
	}

	private IllegalStateException falhaFechamento(Exception causa) {
		LOGGER.error("Erro ao fechar a venda", causa);
		return new IllegalStateException("Erro ao fechar a venda, chame o suporte", causa);
	}

	private boolean vendaIsAberta(Long codVenda) {
		Venda venda = vendas.findByCodigoEquals(codVenda);
		return venda.isAberta();
	}

	public int qtdAbertos() {
		return vendas.qtdVendasEmAberto();
	}

}
