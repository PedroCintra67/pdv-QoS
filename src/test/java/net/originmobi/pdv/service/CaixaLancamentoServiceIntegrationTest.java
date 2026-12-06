package net.originmobi.pdv.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

import javax.persistence.EntityManager;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.transaction.annotation.Transactional;

import net.originmobi.pdv.enumerado.caixa.CaixaTipo;
import net.originmobi.pdv.enumerado.caixa.EstiloLancamento;
import net.originmobi.pdv.enumerado.caixa.TipoLancamento;
import net.originmobi.pdv.model.Caixa;
import net.originmobi.pdv.model.CaixaLancamento;
import net.originmobi.pdv.model.Usuario;
import net.originmobi.pdv.repository.CaixaRepository;
import net.originmobi.pdv.repository.UsuarioRepository;

// Integração bottom-up: o teste é um driver e chama o service real, que grava pelo repository real no MySQL, onde o trigger tr_atualizaValoresCaixa atualiza o saldo do caixa.  
// Mais detalhes em docs/ENTREGA2.md, seção 8.5.
// Os nomes (R1 a R9) e as classes de equivalência (CE) são os mesmos de CaixaLancamentoServiceTest.
// lancamentosDoCaixa (R9): caixa com lançamentos (CE21), caixa sem lançamentos (CE22), lançamentos de outros caixas no banco (CE23); inválida: sem caixa (CE24)
// @Transactional desfaz tudo no fim de cada teste, inclusive o que o trigger mudou.

@RunWith(SpringRunner.class)
@SpringBootTest
@Transactional
public class CaixaLancamentoServiceIntegrationTest {

    @Autowired
    private CaixaLancamentoService service;

    @Autowired
    private CaixaRepository caixas;

    @Autowired
    private UsuarioRepository usuarios;

    @Autowired
    private EntityManager entityManager;

    private Usuario usuario;
    private Caixa caixa;

    @Before
    public void prepararCaixa() { // caixa aberto com R$ 100 de saldo, do usuário gerente
        usuario = usuarios.findById(1L).orElseThrow(AssertionError::new);
        caixa = caixas.save(new Caixa("Caixa integração", CaixaTipo.CAIXA, 100.0, 100.0, 0.0, new Date(), null, usuario));
    }

    // o trigger muda o caixa só no banco: limpa o cache do EntityManager para ler o valor novo
    private Caixa doBanco(Caixa c) {
        entityManager.flush();
        entityManager.clear();
        return caixas.findById(c.getCodigo()).orElseThrow(AssertionError::new);
    }

    @Test
    public void testR5_Suprimento() { // CE1, CE4, CE8, CE12, CE17, CE19: o trigger soma o suprimento na entrada e no saldo
        CaixaLancamento lanc = new CaixaLancamento("", 50.0, TipoLancamento.SUPRIMENTO, EstiloLancamento.ENTRADA, caixa, usuario);

        String obtido = service.lancamento(lanc);
        Caixa atualizado = doBanco(caixa);

        assertEquals("Lançamento realizado com sucesso", obtido);
        assertEquals(50.0, atualizado.getValor_entrada(), 0.0);
        assertEquals(150.0, atualizado.getValor_total(), 0.0);
    }

    @Test
    public void testR4_SangriaIgualAoSaldo() { // CE13, valor limite, e CE16: sangria do saldo todo é aceita, gravada negativa, e o trigger zera o saldo
        CaixaLancamento lanc = new CaixaLancamento("", 100.0, TipoLancamento.SANGRIA, EstiloLancamento.SAIDA, caixa, usuario);

        String obtido = service.lancamento(lanc);
        Caixa atualizado = doBanco(caixa);

        assertEquals("Lançamento realizado com sucesso", obtido);
        assertEquals(100.0, atualizado.getValor_saida(), 0.0);
        assertEquals(0.0, atualizado.getValor_total(), 0.0);
        assertEquals(-100.0, service.lancamentosDoCaixa(atualizado).get(0).getValor(), 0.0);
    }

    @Test
    public void testR4_SangriaUmCentavoAcimaDoSaldo() { // CE14, valor limite, e CE22: recusada, nada é gravado e o saldo não muda
        CaixaLancamento lanc = new CaixaLancamento("", 100.01, TipoLancamento.SANGRIA, EstiloLancamento.SAIDA, caixa, usuario);

        try {
            service.lancamento(lanc);
            fail("Era esperado recusar a sangria acima do saldo");
        } catch (RuntimeException e) {
            assertEquals("Saldo insuficiente para realizar esta operação", e.getMessage());
        }
        Caixa atualizado = doBanco(caixa);
        assertEquals(100.0, atualizado.getValor_total(), 0.0);
        assertEquals(0, service.lancamentosDoCaixa(atualizado).size());
    }

    @Test
    public void testR4_SuprimentoEmCaixaSemSaldo() { // CE12 com saldo nulo: o trigger conta o saldo nulo como zero, a mesma regra que o R4 usa na saída
        Caixa semSaldo = caixas.save(new Caixa("Caixa sem saldo", CaixaTipo.CAIXA, 0.0, null, 0.0, new Date(), null, usuario));
        CaixaLancamento lanc = new CaixaLancamento("", 10.0, TipoLancamento.SUPRIMENTO, EstiloLancamento.ENTRADA, semSaldo, usuario);

        service.lancamento(lanc);
        Caixa obtido = doBanco(semSaldo);

        assertEquals(10.0, obtido.getValor_total(), 0.0);
    }

    @Test
    public void testR3_Observacao250Caracteres() { // CE10, valor limite: o máximo do R3 cabe inteiro na coluna VARCHAR(250)
        String obs = new String(new char[250]).replace('\0', 'a');
        CaixaLancamento lanc = new CaixaLancamento(obs, 10.0, TipoLancamento.SUPRIMENTO, EstiloLancamento.ENTRADA, caixa, usuario);

        service.lancamento(lanc);
        String obtido = service.lancamentosDoCaixa(doBanco(caixa)).get(0).getObservacao();

        assertEquals(obs, obtido);
    }

    @Test
    public void testR8_FalhaAoGravar() { // CE20: erro real do MySQL (usuario_codigo é NOT NULL) vira a mensagem do R8, com o erro como causa
        CaixaLancamento lanc = new CaixaLancamento("", 10.0, TipoLancamento.SUPRIMENTO, EstiloLancamento.ENTRADA, caixa, null);

        try {
            service.lancamento(lanc);
            fail("Era esperado avisar a falha ao gravar");
        } catch (RuntimeException e) {
            assertEquals("Erro ao realizar lançamento, chame o suporte", e.getMessage());
            assertTrue(e.getCause() instanceof DataIntegrityViolationException);
        }
    }

    @Test
    public void testR1_CaixaFechado() { // CE3 e CE22: caixa fechado é recusado, nada é gravado e o saldo não muda (#56)
        Caixa fechado = caixas.save(new Caixa("Caixa fechado", CaixaTipo.CAIXA, 100.0, 100.0, 100.0, new Date(),
                new Timestamp(System.currentTimeMillis()), usuario));
        CaixaLancamento lanc = new CaixaLancamento("", 10.0, TipoLancamento.SUPRIMENTO, EstiloLancamento.ENTRADA, fechado, usuario);

        try {
            service.lancamento(lanc);
            fail("Era esperado recusar o lançamento em caixa fechado");
        } catch (RuntimeException e) {
            assertEquals("Caixa fechado, não é possível realizar lançamento", e.getMessage());
        }
        Caixa atualizado = doBanco(fechado);
        assertEquals(100.0, atualizado.getValor_total(), 0.0);
        assertEquals(0, service.lancamentosDoCaixa(atualizado).size());
    }

    @Test
    public void testR9_LancamentosDoCaixa() { // CE21 e CE23: devolve só os lançamentos do caixa pedido, na ordem, e não os de outro caixa
        Caixa outro = caixas.save(new Caixa("Outro caixa", CaixaTipo.CAIXA, 100.0, 100.0, 0.0, new Date(), null, usuario));
        service.lancamento(new CaixaLancamento("", 50.0, TipoLancamento.SUPRIMENTO, EstiloLancamento.ENTRADA, caixa, usuario));
        service.lancamento(new CaixaLancamento("", 30.0, TipoLancamento.SUPRIMENTO, EstiloLancamento.ENTRADA, outro, usuario));
        service.lancamento(new CaixaLancamento("", 20.0, TipoLancamento.SANGRIA, EstiloLancamento.SAIDA, caixa, usuario));

        List<CaixaLancamento> obtido = service.lancamentosDoCaixa(doBanco(caixa));

        assertEquals(2, obtido.size());
        assertEquals(50.0, obtido.get(0).getValor(), 0.0);
        assertEquals(-20.0, obtido.get(1).getValor(), 0.0);
    }

    @Test
    public void testR9_SemCaixa() { // CE24: sem caixa (o controller passa nulo para código inexistente) devolve lista vazia, mesmo com lançamentos no banco
        service.lancamento(new CaixaLancamento("", 50.0, TipoLancamento.SUPRIMENTO, EstiloLancamento.ENTRADA, caixa, usuario));
        entityManager.flush();

        List<CaixaLancamento> obtido = service.lancamentosDoCaixa(null);

        assertEquals(0, obtido.size());
    }
}
