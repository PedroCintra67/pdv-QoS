package net.originmobi.pdv.service;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import net.originmobi.pdv.model.Titulo;
import net.originmobi.pdv.model.TituloTipo;
import net.originmobi.pdv.model.cartao.CartaoLancamento;
import net.originmobi.pdv.model.cartao.MaquinaCartao;
import net.originmobi.pdv.repository.cartao.CartaoLancamentoRepository;
import net.originmobi.pdv.service.cartao.CartaoLancamentoService;

@RunWith(MockitoJUnitRunner.class)
public class CartaoLancamentoServiceTest {

	@Mock
	private CartaoLancamentoRepository repository;

	@InjectMocks
	private CartaoLancamentoService service;

	@Test
	public void aplicaZeroQuandoTaxasDoDebitoEstaoEmBranco() {
		verificaLancamento("CARTDEB", new MaquinaCartao(), 0.0, 0.0);
	}

	@Test
	public void aplicaZeroQuandoTaxasDoCreditoEstaoEmBranco() {
		verificaLancamento("CARTCRED", new MaquinaCartao(), 0.0, 0.0);
	}

	@Test
	public void preservaTaxasConfiguradas() {
		MaquinaCartao maquina = new MaquinaCartao();
		maquina.setTaxa_credito(2.5);
		maquina.setTaxa_antecipacao(1.0);
		verificaLancamento("CARTCRED", maquina, 2.5, 1.0);
	}

	private void verificaLancamento(String sigla, MaquinaCartao maquina, double taxa, double antecipacao) {
		TituloTipo tipo = new TituloTipo();
		tipo.setSigla(sigla);
		Titulo titulo = new Titulo();
		titulo.setTipo(tipo);
		titulo.setMaquina(maquina);

		service.lancamento(200.0, Optional.of(titulo));

		ArgumentCaptor<CartaoLancamento> captor = ArgumentCaptor.forClass(CartaoLancamento.class);
		verify(repository).save(captor.capture());
		CartaoLancamento lancamento = captor.getValue();
		assertEquals(taxa, lancamento.getTaxa(), 0.001);
		assertEquals(2 * taxa, lancamento.getVlTaxa(), 0.001);
		assertEquals(200 - 2 * taxa, lancamento.getVlLiqParcela(), 0.001);
		assertEquals(antecipacao, lancamento.getTaxaAntecipacao(), 0.001);
		assertEquals(2 * antecipacao, lancamento.getVlTaxaAntecipacao(), 0.001);
		assertEquals(200 - 2 * antecipacao, lancamento.getVlLiqAntecipacao(), 0.001);
	}
}
