package net.originmobi.pdv.e2e;

import static org.junit.Assert.assertEquals;

import java.net.URL;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.openqa.selenium.Alert;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

// Teste de sistema (E2E) do suprimento e da retirada pela tela de gerenciar caixa, com Selenium. Mais detalhes em docs/ENTREGA2.md, seção 8.6.
// Os nomes (R1, R4 e R5) e as classes de equivalência (CE) são os mesmos de CaixaLancamentoServiceTest, e cada teste vem de um caso manual (LC) da planilha.
// Cada teste abre um navegador novo, cria pelo banco um caixa aberto com R$ 100 de saldo e apaga tudo no fim.

public class SuprimentoRetiradaE2EIT {

    private static final String DB_URL = env("DB_URL",
            "jdbc:mysql://pdv-db/pdv?allowPublicKeyRetrieval=true&useSSL=false");
    private static final String DB_USER = env("DB_USER", "root");
    private static final String DB_PASSWORD = env("DB_PASSWORD", "123456");
    private static final String APP_URL = env("APP_BASE_URL", "http://pdv-app:8080");
    private static final String SELENIUM_URL = env("SELENIUM_REMOTE_URL", "http://selenium:4444/wd/hub");

    private WebDriver driver;
    private PaginaGerenciarCaixa pagina;
    private long caixa;
    private final List<Long> caixasJaAbertos = new ArrayList<>();

    @Before
    public void abrirNavegador() throws Exception {
        // só pode haver um caixa aberto: os que já estavam abertos são reabertos no @After
        try (Connection conexao = conecta();
                ResultSet abertos = conexao.createStatement()
                        .executeQuery("select codigo from caixa where data_fechamento is null")) {
            while (abertos.next())
                caixasJaAbertos.add(abertos.getLong(1));
        }
        for (Long codigo : caixasJaAbertos)
            executa("update caixa set data_fechamento = now() where codigo = ?", codigo);

        caixa = criaCaixaAberto();

        driver = new RemoteWebDriver(new URL(SELENIUM_URL), new ChromeOptions());
        WebDriverWait espera = new WebDriverWait(driver, 20);
        driver.get(APP_URL + "/login");
        driver.findElement(By.id("user")).sendKeys("gerente");
        driver.findElement(By.id("password")).sendKeys("123");
        driver.findElement(By.id("btn-login")).click();
        espera.until(ExpectedConditions.not(ExpectedConditions.urlContains("/login")));

        pagina = new PaginaGerenciarCaixa(driver, espera).abrir(caixa);
    }

    @After
    public void fecharNavegador() throws Exception {
        try {
            if (driver != null)
                driver.quit();
        } finally {
            executa("delete from caixa_lancamento where caixa_codigo = ?", caixa);
            executa("delete from caixa where codigo = ?", caixa);
            for (Long codigo : caixasJaAbertos)
                executa("update caixa set data_fechamento = null where codigo = ?", codigo);
        }
    }

    @Test
    public void testR5_Suprimento() throws Exception { // LC01; CE1, CE4, CE10, CE12, CE17, CE19: o suprimento aparece na tabela e soma no saldo
        String obtido = pagina.fazerSuprimento("5000", "Troco do dia");

        assertEquals("Lançamento realizado com sucesso", obtido);
        assertEquals(Arrays.asList("Troco do dia", "R$ 50,00", "ENTRADA"), pagina.ultimoLancamento());
        assertEquals("150,00", pagina.saldoTotal());
        assertEquals(150.0, saldoNoBanco(), 0.001);
    }

    @Test
    public void testR4_SangriaIgualAoSaldo() throws Exception { // LC06; CE8, CE13 (limite), CE16, CE19: retirar todo o saldo é aceito, com a observação padrão
        String obtido = pagina.fazerRetirada("10000", "");

        assertEquals("Lançamento realizado com sucesso", obtido);
        assertEquals(Arrays.asList("Sangria de caixa", "R$ -100,00", "SAIDA"), pagina.ultimoLancamento());
        assertEquals("0,00", pagina.saldoTotal());
        assertEquals(0.0, saldoNoBanco(), 0.001);
    }

    @Test
    public void testR4_SangriaUmCentavoAcimaDoSaldo() throws Exception { // LC05; CE14 (limite): retirar acima do saldo é recusado com mensagem, e nada é gravado
        String obtido = pagina.fazerRetirada("10001", "");

        assertEquals("Saldo insuficiente para realizar esta operação", obtido);
        assertEquals(1, pagina.quantidadeDeLancamentos()); // só a abertura
        assertEquals("100,00", pagina.saldoTotal());
        assertEquals(100.0, saldoNoBanco(), 0.001);
    }

    @Test
    public void testR1_CaixaFechado() throws Exception { // LC14; CE3: o caixa é fechado com a tela aberta, como em outra aba, e o suprimento é recusado (#56)
        executa("update caixa set data_fechamento = now() where codigo = ?", caixa);

        String obtido = pagina.fazerSuprimento("1000", "");

        assertEquals("Caixa fechado, não é possível realizar lançamento", obtido);
        assertEquals(1, pagina.quantidadeDeLancamentos());
        assertEquals(100.0, saldoNoBanco(), 0.001);
    }

    // Page Object da tela de gerenciar caixa (/caixa/gerenciar/{codigo}) e dos modais de suprimento e retirada
    private static class PaginaGerenciarCaixa {

        private static final By BOTAO_SUPRIMENTO = By.id("btnSuprimento");
        private static final By VALOR_SUPRIMENTO = By.id("idvalor");
        private static final By OBSERVACAO_SUPRIMENTO = By.id("idObs");
        private static final By CONFIRMAR_SUPRIMENTO = By.cssSelector(".btn-suprimento-caixa");
        private static final By BOTAO_RETIRADA = By.id("btnSangria");
        private static final By VALOR_RETIRADA = By.id("idvl");
        private static final By OBSERVACAO_RETIRADA = By.id("idobs");
        private static final By CONFIRMAR_RETIRADA = By.cssSelector(".btn-Sangria-Sangria");
        private static final By TABELA = By.cssSelector("#tabLancamentos table");
        private static final By LANCAMENTOS = By.cssSelector("#tabLancamentos tbody tr");
        private static final By SALDO_TOTAL = By.cssSelector("input#valorTotal"); // o label do saldo também tem id valorTotal

        private final WebDriver driver;
        private final WebDriverWait espera;

        PaginaGerenciarCaixa(WebDriver driver, WebDriverWait espera) {
            this.driver = driver;
            this.espera = espera;
        }

        PaginaGerenciarCaixa abrir(long codigo) {
            driver.get(APP_URL + "/caixa/gerenciar/" + codigo);
            espera.until(ExpectedConditions.elementToBeClickable(BOTAO_SUPRIMENTO));
            return this;
        }

        String fazerSuprimento(String valor, String observacao) {
            return lancar(BOTAO_SUPRIMENTO, VALOR_SUPRIMENTO, OBSERVACAO_SUPRIMENTO, CONFIRMAR_SUPRIMENTO, valor, observacao);
        }

        String fazerRetirada(String valor, String observacao) {
            return lancar(BOTAO_RETIRADA, VALOR_RETIRADA, OBSERVACAO_RETIRADA, CONFIRMAR_RETIRADA, valor, observacao);
        }

        // Abre o modal, digita como o usuário (o valor em centavos, pela máscara), confirma e devolve o texto do alerta.
        // Depois do alerta, o JS recarrega a tabela e os saldos: espera os elementos antigos saírem da página.
        private String lancar(By botao, By campoValor, By campoObservacao, By confirmar, String valor, String observacao) {
            WebElement tabelaAntes = driver.findElement(TABELA);
            WebElement saldoAntes = driver.findElement(SALDO_TOTAL);

            driver.findElement(botao).click();
            espera.until(ExpectedConditions.visibilityOfElementLocated(campoValor)).sendKeys(valor);
            driver.findElement(campoObservacao).sendKeys(observacao);
            driver.findElement(confirmar).click();

            Alert alerta = espera.until(ExpectedConditions.alertIsPresent());
            String texto = alerta.getText();
            alerta.accept();

            espera.until(ExpectedConditions.stalenessOf(tabelaAntes));
            espera.until(ExpectedConditions.stalenessOf(saldoAntes));
            return texto;
        }

        List<String> ultimoLancamento() { // descrição, valor e E/S da última linha da tabela
            List<WebElement> linhas = driver.findElements(LANCAMENTOS);
            List<WebElement> colunas = linhas.get(linhas.size() - 1).findElements(By.tagName("td"));
            return Arrays.asList(colunas.get(1).getText(), colunas.get(2).getText(), colunas.get(3).getText());
        }

        int quantidadeDeLancamentos() {
            return driver.findElements(LANCAMENTOS).size();
        }

        String saldoTotal() {
            return driver.findElement(SALDO_TOTAL).getAttribute("value");
        }
    }

    // Cria o caixa como a abertura pela tela deixaria: o lançamento de abertura faz o trigger preencher a entrada e o saldo
    private long criaCaixaAberto() throws Exception {
        try (Connection conexao = conecta();
                PreparedStatement insere = conexao.prepareStatement(
                        "insert into caixa (descricao, valor_abertura, tipo, usuario_codigo, data_cadastro)"
                                + " values ('Caixa E2E', 100, 'CAIXA', 1, curdate())",
                        Statement.RETURN_GENERATED_KEYS)) {
            insere.executeUpdate();
            try (ResultSet chave = insere.getGeneratedKeys()) {
                chave.next();
                long codigo = chave.getLong(1);
                executa("insert into caixa_lancamento (valor, observacao, tipo, estilo, caixa_codigo, usuario_codigo)"
                        + " values (100, 'Abertura de caixa', 'SALDOINICIAL', 'ENTRADA', ?, 1)", codigo);
                return codigo;
            }
        }
    }

    private double saldoNoBanco() throws Exception {
        try (Connection conexao = conecta();
                PreparedStatement consulta = conexao.prepareStatement("select valor_total from caixa where codigo = ?")) {
            consulta.setLong(1, caixa);
            try (ResultSet resultado = consulta.executeQuery()) {
                resultado.next();
                return resultado.getDouble(1);
            }
        }
    }

    private Connection conecta() throws Exception {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private void executa(String sql, long codigo) throws Exception {
        try (Connection conexao = conecta(); PreparedStatement comando = conexao.prepareStatement(sql)) {
            comando.setLong(1, codigo);
            comando.executeUpdate();
        }
    }

    private static String env(String nome, String padrao) {
        String valor = System.getenv(nome);
        return valor == null || valor.isEmpty() ? padrao : valor;
    }
}
