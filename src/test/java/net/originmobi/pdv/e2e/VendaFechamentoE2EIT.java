package net.originmobi.pdv.e2e;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import org.junit.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;

public class VendaFechamentoE2EIT {

	private static final String DB_URL = env("DB_URL",
			"jdbc:mysql://pdv-db/pdv?allowPublicKeyRetrieval=true&useSSL=false");
	private static final String DB_USER = env("DB_USER", "root");
	private static final String DB_PASSWORD = env("DB_PASSWORD", "123456");
	private static final String APP_URL = env("APP_BASE_URL", "http://pdv-app:8080");
	private static final String SELENIUM_URL = env("SELENIUM_REMOTE_URL", "http://selenium:4444/wd/hub");

	@Test
	public void fechaVendaAPrazoPelaInterface() throws Exception {
		pagaVendaAPrazo(true, null, "100,00", 100.0);
	}

	@Test
	public void rejeitaVendaAPrazoSemClientePelaInterface() throws Exception {
		pagaVendaAPrazo(false, null, "6,50", 0.0);
	}

	@Test
	public void fechaVendaComDescontoEEstoquePelaInterface() throws Exception {
		pagaVendaAPrazo(true, "valor_desconto", "90,00", 90.0);
	}

	@Test
	public void fechaVendaComAcrescimoEEstoquePelaInterface() throws Exception {
		pagaVendaAPrazo(true, "valor_acrescimo", "110,00", 110.0);
	}

	private void pagaVendaAPrazo(boolean temCliente, String campoAjuste, String parcela, double total) throws Exception {
		long titulo = 0;
		long venda = 0;
		long produto = 0;
		WebDriver driver = null;

		try {
			titulo = insere("insert into titulo (descricao, tipo_codigo) values ('Dinheiro E2E', 1)");
			venda = insere("insert into venda (observacao, valor_produtos, situacao, pessoa_codigo, usuario_codigo, data_cadastro) "
					+ "values ('Venda E2E', " + (temCliente && campoAjuste == null ? "100.0" : "0.0")
					+ ", 'ABERTA', " + (temCliente ? "1" : "null") + ", 1, now())");
			if (!temCliente)
				insere("insert into venda_produtos (produto_codigo, venda_codigo) values (1, " + venda + ")");
			if (campoAjuste != null) {
				produto = insere("insert into produto (descricao, valor_venda, ativo, fornecedor_codigo, grupo_codigo,"
						+ " categoria_codigo, valor_balanca, balanca, subtributaria, vendavel, controla_estoque, data_cadastro)"
						+ " values ('Produto E2E', 100, 'ATIVO', 1, 1, 1, 0, 0, 0, 'SIM', 'SIM', now())");
				insere("insert into estoque_movimentacao (produto_codigo, tipo, qtd, origem_operacao, data_movimentacao)"
						+ " values (" + produto + ", 'ENTRADA', 2, 'Fixture E2E', current_date)");
				insere("insert into venda_produtos (produto_codigo, venda_codigo) values (" + produto + ", " + venda + ")");
			}

			driver = new RemoteWebDriver(new URL(SELENIUM_URL), new ChromeOptions());
			WebDriverWait wait = new WebDriverWait(driver, 20);

			driver.get(APP_URL + "/login");
			driver.findElement(By.id("user")).sendKeys("gerente");
			driver.findElement(By.id("password")).sendKeys("123");
			driver.findElement(By.id("btn-login")).click();
			wait.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));

			driver.get(APP_URL + "/venda/" + venda);
			wait.until(ExpectedConditions.elementToBeClickable(By.id("btn-venda"))).click();
			new Select(wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("pagamento"))))
					.selectByVisibleText("A Prazo");

			wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(".vlparcela"))).clear();
			driver.findElement(By.cssSelector(".vlparcela")).sendKeys(parcela);
			wait.until(ExpectedConditions.presenceOfElementLocated(
					By.cssSelector(".selectnovo option[value='" + titulo + "']")));
			new Select(driver.findElement(By.cssSelector(".selectnovo"))).selectByValue(Long.toString(titulo));
			if (campoAjuste != null) {
				driver.findElement(By.name(campoAjuste)).clear();
				driver.findElement(By.name(campoAjuste)).sendKeys("10,00");
			}

			driver.findElement(By.cssSelector(".btn-pagamento")).click();
			Alert alerta = wait.until(ExpectedConditions.alertIsPresent());
			assertEquals(temCliente ? "Venda finalizada com sucesso" : "Venda sem cliente, verifique", alerta.getText());
			alerta.accept();

			wait.until(ExpectedConditions.attributeToBe(By.id("statusPedido"), "value", temCliente ? "FECHADA" : "ABERTA"));
			assertRecebimento(venda, temCliente, total);
			if (produto > 0)
				assertSaldoEstoque(produto);
		} finally {
			if (driver != null)
				driver.quit();
			limpa(venda, titulo, produto);
		}
	}

	private void assertSaldoEstoque(long produto) throws Exception {
		try (Connection conexao = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				PreparedStatement consulta = conexao.prepareStatement("select qtd from produto_estoque where produto_codigo = ?")) {
			consulta.setLong(1, produto);
			try (ResultSet resultado = consulta.executeQuery()) {
				assertTrue(resultado.next());
				assertEquals(1, resultado.getInt(1));
			}
		}
	}

	private void assertRecebimento(long venda, boolean esperado, double total) throws Exception {
		try (Connection conexao = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				PreparedStatement consulta = conexao.prepareStatement("select valor_total from receber where venda_codigo = ?")) {
			consulta.setLong(1, venda);
			try (ResultSet resultado = consulta.executeQuery()) {
				assertEquals(esperado, resultado.next());
				if (esperado) {
					assertEquals(total, resultado.getDouble(1), 0.001);
					assertFalse(resultado.next());
				}
			}
		}
	}

	private long insere(String sql) throws Exception {
		try (Connection conexao = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
				Statement comando = conexao.createStatement()) {
			comando.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);
			try (ResultSet chaves = comando.getGeneratedKeys()) {
				if (!chaves.next())
					throw new IllegalStateException("Insert E2E não retornou chave");
				return chaves.getLong(1);
			}
		}
	}

	private void limpa(long venda, long titulo, long produto) throws Exception {
		try (Connection conexao = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
			if (venda > 0) {
				executa(conexao, "delete from parcela where receber_codigo in (select codigo from receber where venda_codigo = ?)", venda);
				executa(conexao, "delete from receber where venda_codigo = ?", venda);
				executa(conexao, "delete from pagamento_tipo_venda where ven_codigo = ?", venda);
				executa(conexao, "delete from venda_produtos where venda_codigo = ?", venda);
				executa(conexao, "delete from venda where codigo = ?", venda);
			}
			if (titulo > 0)
				executa(conexao, "delete from titulo where codigo = ?", titulo);
			if (produto > 0) {
				executa(conexao, "delete from estoque_movimentacao where produto_codigo = ?", produto);
				executa(conexao, "delete from produto_estoque where produto_codigo = ?", produto);
				executa(conexao, "delete from produto where codigo = ?", produto);
			}
		}
	}

	private void executa(Connection conexao, String sql, long codigo) throws Exception {
		try (PreparedStatement comando = conexao.prepareStatement(sql)) {
			comando.setLong(1, codigo);
			comando.executeUpdate();
		}
	}

	private static String env(String nome, String padrao) {
		String valor = System.getenv(nome);
		return valor == null || valor.isEmpty() ? padrao : valor;
	}
}
