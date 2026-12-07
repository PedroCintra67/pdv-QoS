package net.originmobi.pdv.service.notafiscal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.Map;

import javax.persistence.EntityManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import net.originmobi.pdv.enumerado.notafiscal.NotaFiscalTipo;

/** Integração de itens, cálculo de impostos e totais com Spring/JPA e MySQL.
 * Os dados de cada teste são desfeitos pelo rollback da transação.
 */
@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
public class NotaFiscalItemServiceIntegrationTest {

	@Autowired
	private NotaFiscalItemService service;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private EntityManager entityManager;

	private long nota;
	private long totais;
	private long produto;
	private long tributacao;

	@Before
	public void preparar() {
		long empresa = insere("insert into empresa (nome, nome_fantasia, cnpj, regime_tributario_codigo, endereco_codigo) "
				+ "values ('Empresa integração', 'Empresa integração', '11915857000158', 1, 1)");
		tributacao = insere("insert into tributacao (descricao, subs_tributaria, data_cadastro, empresa_codigo) "
				+ "values ('Tributação integração', 0, current_date(), ?)", empresa);
		// A pessoa inicial tem endereço em RO. A UF da regra armazena o código do Estado.
		long uf = jdbc.queryForObject("select c.estado_codigo from pessoa p join endereco e on e.codigo = p.endereco_codigo "
				+ "join cidade c on c.codigo = e.cidade_codigo where p.codigo = 1", Long.class);
		long cst = jdbc.queryForObject("select codigo from cst_csosn where cst_csosn = '00'", Long.class);
		long cfop = jdbc.queryForObject("select codigo from cfop where cfop = '5102'", Long.class);
		long ipi = jdbc.queryForObject("select codigo from cst_ipi where cst = '50'", Long.class);
		insere("insert into tributacao_regra (tributacao_codigo, uf, pis, cofins, cst_pis, cst_cofins, "
				+ "aliq_ipi, aliq_icms, tipo, cst_csosn_codigo, cfop_codigo, cst_ipi_codigo, data_cadastro) "
				+ "values (?, ?, 2, 3, 1, 1, 5, 10, 'SAIDA', ?, ?, ?, current_date())",
				tributacao, Long.toString(uf), cst, cfop, ipi);
		produto = novoProduto("Produto integração", 25.0);
		totais = insere("insert into nota_fiscal_totais (v_bc, v_icms, v_st, v_prod, v_frete, v_seg, "
				+ "v_desc, v_ii, v_ipi, v_pis, v_cofins, v_outros, v_nf) values (0,0,0,0,0,0,0,0,0,0,0,0,0)");
		nota = insere("insert into nota_fiscal (numero, modelo, tipo, natureza_operacao, serie, emissor_codigo, "
				+ "destinatario_codigo, data_cadastro, totais_codigo, frete_tipo_codigo, finalidade_codigo, "
				+ "tipo_emissao, tipo_impressao, procemi, tipo_ambiente) "
				+ "values (1, 55, '1', 'Integração de itens', 1, ?, 1, current_date(), ?, 1, 1, 1, 1, 0, 2)", empresa, totais);
	}

	@Test
	public void insereItemPersisteImpostosEAtualizaTotais() {
		assertEquals("ok", service.insere(produto, nota, 2, NotaFiscalTipo.SAIDA));
		sincroniza();
		Map<String, Object> item = item(produto);
		assertEquals(produto, numero(item, "cod_prod").longValue());
		assertEquals(nota, numero(item, "nota_fiscal_codigo").longValue());
		assertEquals(2, numero(item, "qtd").intValue());
		assertEquals("UN", item.get("unidade_tribu"));
		assertEquals("5102", item.get("cfop"));
		assertEquals(25.0, numero(item, "vl_uni_tribu").doubleValue(), 0.0001);
		assertEquals(50.0, numero(item, "vl_total").doubleValue(), 0.0001);
		assertImpostos(numero(item, "imposto_codigo").longValue(), 50.0);
		assertTotais(50.0);
	}

	@Test
	public void somaQuantidadeReprecificaSemDuplicarItemOuImposto() {
		service.insere(produto, nota, 2, NotaFiscalTipo.SAIDA);
		sincroniza();
		Map<String, Object> antes = item(produto);
		jdbc.update("update produto set valor_venda = 12 where codigo = ?", produto);
		entityManager.clear();
		assertEquals("ok", service.insere(produto, nota, 2, NotaFiscalTipo.SAIDA));
		sincroniza();
		Map<String, Object> depois = item(produto);
		assertEquals(numero(antes, "codigo").longValue(), numero(depois, "codigo").longValue());
		assertEquals(numero(antes, "imposto_codigo").longValue(), numero(depois, "imposto_codigo").longValue());
		assertEquals(1, contaItens());
		assertEquals(4, numero(depois, "qtd").intValue());
		assertEquals(12.0, numero(depois, "vl_uni_tribu").doubleValue(), 0.0001);
		assertEquals(48.0, numero(depois, "vl_total").doubleValue(), 0.0001);
		assertImpostos(numero(depois, "imposto_codigo").longValue(), 48.0);
		assertTotais(48.0);
	}

	@Test
	public void totalizaDoisProdutosSemAlterarPrimeiroItem() {
		long segundo = novoProduto("Segundo produto integração", 10.0);
		service.insere(produto, nota, 2, NotaFiscalTipo.SAIDA);
		sincroniza();
		service.insere(segundo, nota, 3, NotaFiscalTipo.SAIDA);
		sincroniza();
		assertEquals(2, contaItens());
		assertEquals(2, numero(item(produto), "qtd").intValue());
		assertEquals(50.0, numero(item(produto), "vl_total").doubleValue(), 0.0001);
		assertEquals(30.0, numero(item(segundo), "vl_total").doubleValue(), 0.0001);
		assertTotais(80.0);
	}

	@Test
	public void regraDeOutraUfNaoPersisteItemNemImposto() {
		jdbc.update("update tributacao_regra set uf = (select codigo from estado where sigla = 'SP') "
				+ "where tributacao_codigo = ?", tributacao);
		int impostosAntes = jdbc.queryForObject("select count(*) from nota_fiscal_item_imposto", Integer.class);
		try {
			service.insere(produto, nota, 2, NotaFiscalTipo.SAIDA);
			fail("Deveria recusar tributação de outra UF");
		} catch (RuntimeException e) {
			assertEquals("Nenhuma regra de tributação cadastrada para a UF do destinatário", e.getMessage());
		}
		assertEquals(0, contaItens());
		assertEquals(impostosAntes, jdbc.queryForObject("select count(*) from nota_fiscal_item_imposto", Integer.class).intValue());
		assertTotais(0.0);
	}

	@Test
	public void quantidadeInvalidaPreservaItemImpostoETotaisPersistidos() {
		service.insere(produto, nota, 2, NotaFiscalTipo.SAIDA);
		sincroniza();
		Map<String, Object> antes = item(produto);
		try {
			service.insere(produto, nota, 0, NotaFiscalTipo.SAIDA);
			fail("Deveria recusar quantidade zero");
		} catch (RuntimeException e) {
			assertEquals("Quantidade inválida, informe um valor maior que zero", e.getMessage());
		}
		Map<String, Object> depois = item(produto);
		assertEquals(antes, depois);
		assertEquals(1, contaItens());
		assertImpostos(numero(depois, "imposto_codigo").longValue(), 50.0);
		assertTotais(50.0);
	}

	private long novoProduto(String descricao, double preco) {
		return insere("insert into produto (descricao, valor_venda, balanca, ativo, fornecedor_codigo, grupo_codigo, "
				+ "unidade, subtributaria, categoria_codigo, ncm, cest, vendavel, controla_estoque, tributacao_codigo, "
				+ "bc_icms_codigo, data_cadastro) values (?, ?, 0, 'ATIVO', 1, 1, 'UN', 0, 1, '12345678', '', "
				+ "'SIM', 'NAO', ?, 4, current_date())", descricao, preco, tributacao);
	}

	private void sincroniza() {
		entityManager.flush();
		entityManager.clear();
	}

	private int contaItens() {
		return jdbc.queryForObject("select count(*) from nota_fiscal_item where nota_fiscal_codigo = ?", Integer.class, nota);
	}

	private Map<String, Object> item(long codigoProduto) {
		return jdbc.queryForMap("select * from nota_fiscal_item where nota_fiscal_codigo = ? and cod_prod = ?", nota, codigoProduto);
	}

	private Number numero(Map<String, Object> linha, String campo) {
		assertNotNull(campo, linha.get(campo));
		return (Number) linha.get(campo);
	}

	private void assertImpostos(long codigo, double base) {
		Map<String, Object> imposto = jdbc.queryForMap("select * from nota_fiscal_item_imposto where codigo = ?", codigo);
		assertEquals(base, numero(imposto, "v_bc").doubleValue(), 0.0001);
		assertEquals(base * 0.10, numero(imposto, "v_icms").doubleValue(), 0.0001);
		assertEquals(base * 0.02, numero(imposto, "v_pis").doubleValue(), 0.0001);
		assertEquals(base * 0.03, numero(imposto, "v_cofins").doubleValue(), 0.0001);
		assertEquals(base * 0.05, numero(imposto, "v_ipi").doubleValue(), 0.0001);
	}

	private void assertTotais(double base) {
		Map<String, Object> total = jdbc.queryForMap("select * from nota_fiscal_totais where codigo = ?", totais);
		assertEquals(base, numero(total, "v_prod").doubleValue(), 0.0001);
		assertEquals(base * 0.10, numero(total, "v_icms").doubleValue(), 0.0001);
		assertEquals(base * 0.02, numero(total, "v_pis").doubleValue(), 0.0001);
		assertEquals(base * 0.03, numero(total, "v_cofins").doubleValue(), 0.0001);
		assertEquals(base * 0.05, numero(total, "v_ipi").doubleValue(), 0.0001);
		assertEquals(base * 1.05, numero(total, "v_nf").doubleValue(), 0.0001);
	}

	private long insere(String sql, Object... parametros) {
		KeyHolder chave = new GeneratedKeyHolder();
		jdbc.update(conexao -> {
			PreparedStatement statement = conexao.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
			for (int i = 0; i < parametros.length; i++) statement.setObject(i + 1, parametros[i]);
			return statement;
		}, chave);
		return chave.getKey().longValue();
	}
}
