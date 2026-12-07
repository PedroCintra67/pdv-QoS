package net.originmobi.pdv.e2e;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

/** E2E do cadastro de produtos; PR01 da planilha de testes manuais de Gabriel. */
public class ProdutoCadastroEdicaoE2EIT {

	private static final String DB_URL = env("DB_URL",
			"jdbc:mysql://pdv-db/pdv?allowPublicKeyRetrieval=true&useSSL=false");
	private static final String DB_USER = env("DB_USER", "root");
	private static final String DB_PASSWORD = env("DB_PASSWORD", "123456");
	private static final String APP_URL = env("APP_BASE_URL", "http://pdv-app:8080");
	private static final String SELENIUM_URL = env("SELENIUM_REMOTE_URL", "http://selenium:4444/wd/hub");

	private WebDriver driver;
	private PaginaProduto pagina;
	private String descricaoCriada;

	@Before
	public void abrirNavegador() throws Exception {
		driver = new RemoteWebDriver(new URL(SELENIUM_URL), new ChromeOptions());
		WebDriverWait wait = new WebDriverWait(driver, 20);
		driver.get(APP_URL + "/login");
		driver.findElement(By.id("user")).sendKeys("gerente");
		driver.findElement(By.id("password")).sendKeys("123");
		driver.findElement(By.id("btn-login")).click();
		wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));
		pagina = new PaginaProduto(driver, wait);
	}

	@After
	public void fecharNavegadorELimparProduto() throws Exception {
		try {
			if (driver != null)
				driver.quit();
		} finally {
			// A descrição única permite limpar também se uma asserção falhar após o cadastro.
			if (descricaoCriada != null)
				limpaProduto();
		}
	}

	@Test
	public void cadastraProdutoValidoEReabreComOsDadosPreservados() throws Exception { // PR01
		descricaoCriada = "Teste PR01 E2E " + UUID.randomUUID().toString().substring(0, 12);
		pagina.abrirNovo();
		Map<String, String> referencias = pagina.preencherDadosValidos(descricaoCriada);
		// Os dígitos são digitados pela máscara, como no teste manual: 500 vira 5,00.
		assertEquals("5,00", pagina.valor("valor_custo"));
		assertEquals("10,00", pagina.valor("valor_venda"));
		assertEquals("Produdo cadastrado com sucesso", pagina.salvar()); // Texto atual da aplicação.
		long codigo = pagina.buscarNaLista(descricaoCriada);
		captura("PR01-lista.png");
		pagina.abrirEdicaoDaLinha(descricaoCriada);

		assertEquals(Long.toString(codigo), pagina.valor("codigo"));
		assertEquals(descricaoCriada, pagina.valor("descricao"));
		assertEquals("5,00", pagina.valor("valor_custo"));
		assertEquals("10,00", pagina.valor("valor_venda"));
		assertEquals("UN", pagina.valor("unidade"));
		assertEquals("12345678", pagina.valor("ncm"));
		assertEquals("", pagina.valor("cest"));
		assertEquals("", pagina.valor("data_validade"));
		assertEquals("NAO", pagina.selecionado("balanca"));
		assertEquals("ATIVO", pagina.selecionado("ativo"));
		assertEquals("NAO", pagina.selecionado("controla_estoque"));
		assertEquals("SIM", pagina.selecionado("vendavel"));
		assertEquals("NAO", pagina.selecionado("subtributaria"));
		assertEquals("", pagina.selecionado("tributacao"));
		assertEquals("", pagina.selecionado("modBcIcms"));
		for (Map.Entry<String, String> referencia : referencias.entrySet())
			assertEquals(referencia.getValue(), pagina.selecionado(referencia.getKey()));
		confereNoBanco(codigo, referencias);
		captura("PR01-formulario-reaberto.png");
	}

	private void confereNoBanco(long codigo, Map<String, String> referencias) throws Exception {
		try (Connection conexao = conecta();
				PreparedStatement consulta = conexao.prepareStatement("select * from produto where descricao = ?")) {
			consulta.setString(1, descricaoCriada);
			try (ResultSet produto = consulta.executeQuery()) {
				assertTrue("O produto deve existir no banco", produto.next());
				assertEquals(codigo, produto.getLong("codigo"));
				assertEquals(descricaoCriada, produto.getString("descricao"));
				assertEquals(5.0, produto.getDouble("valor_custo"), 0.0001);
				assertEquals(10.0, produto.getDouble("valor_venda"), 0.0001);
				assertEquals("UN", produto.getString("unidade"));
				assertEquals("12345678", produto.getString("ncm"));
				assertEquals("", produto.getString("cest"));
				assertNull(produto.getDate("data_validade"));
				assertNull(produto.getObject("tributacao_codigo"));
				assertNull(produto.getObject("bc_icms_codigo"));
				assertEquals(0, produto.getInt("balanca"));
				assertEquals(0, produto.getInt("subtributaria"));
				assertEquals("ATIVO", produto.getString("ativo"));
				assertEquals("NAO", produto.getString("controla_estoque"));
				assertEquals("SIM", produto.getString("vendavel"));
				for (Map.Entry<String, String> referencia : referencias.entrySet())
					assertEquals(Long.parseLong(referencia.getValue()), produto.getLong(referencia.getKey() + "_codigo"));
				assertFalse("Não deve criar produtos duplicados", produto.next());
			}
		}
	}

	private void limpaProduto() throws Exception {
		try (Connection conexao = conecta()) {
			conexao.setAutoCommit(false);
			try {
				// O cadastro cria estoque via trigger. Não alteramos produtos preexistentes.
				for (String sql : new String[] {
						"delete e from produto_estoque e join produto p on p.codigo=e.produto_codigo where p.descricao=?",
						"delete from produto where descricao=?" }) {
					try (PreparedStatement comando = conexao.prepareStatement(sql)) {
						comando.setString(1, descricaoCriada);
						comando.executeUpdate();
					}
				}
				conexao.commit();
			} catch (Exception e) {
				conexao.rollback();
				throw e;
			}
		}
	}

	private Connection conecta() throws Exception {
		return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
	}

	private void captura(String nome) throws Exception {
		Path pasta = Paths.get("target", "e2e-evidencias", "produtos");
		Files.createDirectories(pasta);
		Files.write(pasta.resolve(nome), ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES));
	}

	/** Opera as telas; as asserções e os resultados esperados ficam no teste. */
	private static class PaginaProduto {
		private final WebDriver driver;
		private final WebDriverWait wait;

		PaginaProduto(WebDriver driver, WebDriverWait wait) {
			this.driver = driver;
			this.wait = wait;
		}

		void abrirNovo() {
			driver.get(APP_URL + "/produto");
			wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("a[href='/produto/form']"))).click();
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("form_produto")));
		}

		Map<String, String> preencherDadosValidos(String descricao) {
			preencher("descricao", descricao);
			Map<String, String> referencias = new LinkedHashMap<>();
			for (String nome : new String[] { "fornecedor", "categoria", "grupo" }) {
				Select select = new Select(campo(nome));
				select.selectByIndex(0);
				referencias.put(nome, select.getFirstSelectedOption().getAttribute("value"));
			}
			selecionar("balanca", "NAO");
			preencher("valor_custo", "500");
			preencher("valor_venda", "1000");
			selecionar("ativo", "ATIVO");
			selecionar("controla_estoque", "NAO");
			selecionar("vendavel", "SIM");
			preencher("unidade", "UN");
			selecionar("subtributaria", "NAO");
			preencher("ncm", "12345678");
			selecionar("tributacao", "");
			selecionar("modBcIcms", "");
			return referencias;
		}

		String salvar() {
			wait.until(ExpectedConditions.elementToBeClickable(By.cssSelector("#form_produto input[type='submit']"))).click();
			return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".alert-success > span"))).getText();
		}

		long buscarNaLista(String descricao) {
			WebElement busca = wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("input[placeholder='Buscar produtos']")));
			busca.clear();
			busca.sendKeys(descricao);
			busca.findElement(By.xpath("ancestor::form")).findElement(By.cssSelector("button[type='submit']")).click();
			WebElement linha = wait.until(ExpectedConditions.visibilityOfElementLocated(linha(descricao)));
			return Long.parseLong(linha.findElements(By.tagName("td")).get(0).getText());
		}

		void abrirEdicaoDaLinha(String descricao) {
			wait.until(ExpectedConditions.visibilityOfElementLocated(linha(descricao))).findElement(By.cssSelector("a")).click();
			wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("form_produto")));
		}

		String valor(String nome) {
			return campo(nome).getAttribute("value");
		}

		String selecionado(String nome) {
			return new Select(campo(nome)).getFirstSelectedOption().getAttribute("value");
		}

		private WebElement campo(String nome) {
			// O HTML tem IDs repetidos em Ativo/Controla Estoque; name identifica cada campo.
			return driver.findElement(By.cssSelector("#form_produto [name='" + nome + "']"));
		}

		private void preencher(String nome, String texto) {
			WebElement campo = campo(nome);
			campo.clear();
			campo.sendKeys(texto, Keys.TAB);
		}

		private void selecionar(String nome, String valor) {
			new Select(campo(nome)).selectByValue(valor);
		}

		private By linha(String descricao) {
			return By.xpath("//table/tbody/tr[td[2][normalize-space(.)='" + descricao + "']]");
		}
	}

	private static String env(String nome, String padrao) {
		String valor = System.getenv(nome);
		return valor == null || valor.isEmpty() ? padrao : valor;
	}
}
