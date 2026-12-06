package net.originmobi.pdv.service;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import net.originmobi.pdv.enumerado.caixa.EstiloLancamento;
import net.originmobi.pdv.enumerado.caixa.TipoLancamento;
import net.originmobi.pdv.model.Caixa;
import net.originmobi.pdv.model.CaixaLancamento;
import net.originmobi.pdv.repository.CaixaLancamentoRepository;

@Service
public class CaixaLancamentoService {

	private final CaixaLancamentoRepository caixaLancamento;

	public CaixaLancamentoService(CaixaLancamentoRepository caixaLancamento) {
		this.caixaLancamento = caixaLancamento;
	}

	@Transactional(readOnly = false, propagation = Propagation.REQUIRED)
	public String lancamento(CaixaLancamento lancamento) {
		Caixa caixa = lancamento.getCaixa().orElse(null);
		if (caixa == null)
			throw new IllegalStateException("Nenhum caixa aberto");

		if (caixa.getData_fechamento() != null)
			throw new IllegalStateException("Caixa fechado, não é possível realizar lançamento");

		Double valor = lancamento.getValor();
		if (valor == null || valor <= 0)
			throw new IllegalArgumentException("Valor do lançamento inválido");

		String observacao = Optional.ofNullable(lancamento.getObservacao()).orElse("");
		if (observacao.length() > 250)
			throw new IllegalArgumentException("Quantidade máxima de caracteres para observação é de 250");

		if (lancamento.getEstilo() == EstiloLancamento.SAIDA) {
			// saldo nulo conta como zero, igual ao trigger tr_atualizaValoresCaixa
			Double saldo = Optional.ofNullable(caixa.getValor_total()).orElse(0.0);
			if (valor > saldo)
				throw new IllegalStateException("Saldo insuficiente para realizar esta operação");

			// o trigger soma o valor no saldo, então a saída é gravada negativa
			lancamento.setValor(-valor);
		}

		if (observacao.isEmpty()) {
			if (lancamento.getTipo() == TipoLancamento.SANGRIA)
				observacao = "Sangria de caixa";
			else if (lancamento.getTipo() == TipoLancamento.SUPRIMENTO)
				observacao = "Suprimento de caixa";
		}

		lancamento.setObservacao(observacao);
		lancamento.setData_cadastro(new Timestamp(System.currentTimeMillis()));

		try {
			caixaLancamento.save(lancamento);
		} catch (Exception e) {
			throw new IllegalStateException("Erro ao realizar lançamento, chame o suporte", e);
		}

		return "Lançamento realizado com sucesso";
	}

	public List<CaixaLancamento> lancamentosDoCaixa(Caixa caixa) {
		return caixaLancamento.findByCaixaEquals(caixa);
	}
}
