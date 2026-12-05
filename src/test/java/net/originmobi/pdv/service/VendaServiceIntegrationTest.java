package net.originmobi.pdv.service;

import static org.junit.Assert.assertEquals;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import javax.persistence.EntityManager;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import net.originmobi.pdv.enumerado.VendaSituacao;
import net.originmobi.pdv.enumerado.caixa.CaixaTipo;
import net.originmobi.pdv.enumerado.cartao.CartaoTipo;
import net.originmobi.pdv.model.Caixa;
import net.originmobi.pdv.model.PagamentoTipo;
import net.originmobi.pdv.model.Parcela;
import net.originmobi.pdv.model.Pessoa;
import net.originmobi.pdv.model.Titulo;
import net.originmobi.pdv.model.TituloTipo;
import net.originmobi.pdv.model.Usuario;
import net.originmobi.pdv.model.Venda;
import net.originmobi.pdv.model.cartao.CartaoLancamento;
import net.originmobi.pdv.model.cartao.MaquinaCartao;
import net.originmobi.pdv.repository.PagamentoTipoRespository;
import net.originmobi.pdv.repository.ParcelaRepository;
import net.originmobi.pdv.repository.PessoaRepository;
import net.originmobi.pdv.repository.TituloRepository;
import net.originmobi.pdv.repository.TituloTipoRepository;
import net.originmobi.pdv.repository.UsuarioRepository;
import net.originmobi.pdv.repository.VendaRepository;

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
public class VendaServiceIntegrationTest {

	@Autowired
	private VendaService vendaService;

	@Autowired
	private VendaRepository vendas;

	@Autowired
	private PessoaRepository pessoas;

	@Autowired
	private UsuarioRepository usuarios;

	@Autowired
	private PagamentoTipoRespository pagamentos;

	@Autowired
	private TituloTipoRepository tiposTitulo;

	@Autowired
	private TituloRepository titulos;

	@Autowired
	private ParcelaRepository parcelas;

	@Autowired
	private EntityManager entityManager;

	@Test
	public void fechaVendaAPrazoPersisteVendaEParcela() {
		PagamentoTipo pagamento = pagamentos.findById(2L).orElseThrow(AssertionError::new);
		List<Parcela> geradas = fechaVendaAPrazo(pagamento, 10.0, 20.0, new String[] { "100" });
		assertEquals(1, geradas.size());
		assertParcela(geradas.get(0), 1, 110.0, 30);
	}

	@Test
	public void fechaVendaAPrazoPersisteDuasParcelasComVencimentosDistintos() {
		PagamentoTipo pagamento = new PagamentoTipo("Duas parcelas integração", "30/60", Date.valueOf(LocalDate.now()));
		pagamento.setQtd_parcelas(2);
		pagamento = pagamentos.save(pagamento);

		List<Parcela> geradas = fechaVendaAPrazo(pagamento, 0.0, 0.0, new String[] { "50", "50" });
		assertEquals(2, geradas.size());
		assertParcela(geradas.get(0), 1, 50.0, 30);
		assertParcela(geradas.get(1), 2, 50.0, 60);
	}

	@Test
	public void fechaVendaNoDebitoComTaxasEmBranco() {
		verificaVendaNoCartaoSemTaxas(2L, CartaoTipo.DEBITO);
	}

	@Test
	public void fechaVendaNoCreditoComTaxasEmBranco() {
		verificaVendaNoCartaoSemTaxas(3L, CartaoTipo.CREDITO);
	}

	private void verificaVendaNoCartaoSemTaxas(long codigoTipoTitulo, CartaoTipo tipoCartao) {
		Usuario usuario = usuarios.findById(1L).orElseThrow(AssertionError::new);
		Caixa banco = new Caixa("Banco integração", CaixaTipo.BANCO, 0.0, 0.0, 0.0,
				Date.valueOf(LocalDate.now()), null, usuario);
		entityManager.persist(banco);
		MaquinaCartao maquina = new MaquinaCartao();
		maquina.setDescricao("Máquina integração");
		maquina.setBanco(banco);
		entityManager.persist(maquina);

		Titulo titulo = new Titulo();
		titulo.setDescricao("Cartão integração");
		titulo.setTipo(tiposTitulo.findById(codigoTipoTitulo).orElseThrow(AssertionError::new));
		titulo.setMaquina(maquina);
		titulo = titulos.save(titulo);
		Long codigoVenda = novaVenda(usuario).getCodigo();

		String mensagem = vendaService.fechaVenda(codigoVenda, 1L, 100.0, 0.0, 0.0,
				new String[] { "100" }, new String[] { titulo.getCodigo().toString() });

		entityManager.flush();
		entityManager.clear();
		assertEquals("Venda finalizada com sucesso", mensagem);
		assertEquals(VendaSituacao.FECHADA, vendas.findByCodigoEquals(codigoVenda).getSituacao());
		CartaoLancamento lancamento = entityManager.createQuery(
				"select l from CartaoLancamento l where l.maquina_cartao.codigo = :maquina", CartaoLancamento.class)
				.setParameter("maquina", maquina.getCodigo()).getSingleResult();
		assertEquals(tipoCartao, lancamento.getTipo());
		assertEquals(0.0, lancamento.getTaxa(), 0.0);
		assertEquals(0.0, lancamento.getTaxaAntecipacao(), 0.0);
		assertEquals(100.0, lancamento.getVlLiqParcela(), 0.0);
		assertEquals(100.0, lancamento.getVlLiqAntecipacao(), 0.0);
	}

	private List<Parcela> fechaVendaAPrazo(PagamentoTipo pagamento, double desconto, double acrescimo,
			String[] valores) {
		TituloTipo dinheiro = tiposTitulo.findById(1L).orElseThrow(AssertionError::new);

		Titulo titulo = new Titulo();
		titulo.setDescricao("Dinheiro integração");
		titulo.setTipo(dinheiro);
		titulo = titulos.save(titulo);

		Long codigoVenda = novaVenda(usuarios.findById(1L).orElseThrow(AssertionError::new)).getCodigo();

		String[] codigosTitulo = new String[valores.length];
		Arrays.fill(codigosTitulo, titulo.getCodigo().toString());
		String mensagem = vendaService.fechaVenda(codigoVenda, pagamento.getCodigo(), 100.0, desconto, acrescimo,
				valores, codigosTitulo);

		entityManager.flush();
		entityManager.clear();

		Venda vendaFechada = vendas.findByCodigoEquals(codigoVenda);
		assertEquals("Venda finalizada com sucesso", mensagem);
		assertEquals(VendaSituacao.FECHADA, vendaFechada.getSituacao());
		assertEquals(100.0 + acrescimo - desconto, vendaFechada.getValor_total(), 0.0);
		assertEquals(desconto, vendaFechada.getValor_desconto(), 0.0);
		assertEquals(acrescimo, vendaFechada.getValor_acrescimo(), 0.0);
		return parcelas.findAll().stream()
				.filter(item -> item.getReceber().getVenda().getCodigo().equals(codigoVenda))
				.sorted(Comparator.comparingInt(Parcela::getSequencia))
				.collect(Collectors.toList());
	}

	private Venda novaVenda(Usuario usuario) {
		Pessoa pessoa = pessoas.findById(1L).orElseThrow(AssertionError::new);
		Venda venda = new Venda();
		venda.setSituacao(VendaSituacao.ABERTA);
		venda.setValor_produtos(100.0);
		venda.setData_cadastro(new Timestamp(System.currentTimeMillis()));
		venda.setPessoa(pessoa);
		venda.setUsuario(usuario);
		return vendas.save(venda);
	}

	private void assertParcela(Parcela parcela, int sequencia, double valor, int dias) {
		assertEquals(sequencia, parcela.getSequencia());
		assertEquals(valor, parcela.getValor_total(), 0.0);
		assertEquals(valor, parcela.getValor_restante(), 0.0);
		assertEquals(Date.valueOf(LocalDate.now().plusDays(dias)), parcela.getData_vencimento());
	}
}
