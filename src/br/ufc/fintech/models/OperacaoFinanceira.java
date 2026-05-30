package br.ufc.fintech.models;

import java.time.LocalDateTime;
import java.io.Serializable;

public abstract class OperacaoFinanceira implements Serializable {

	private static final long serialVersionUID = -8422634801164811172L;
	private String idTransacao;
	private double valor;
	private LocalDateTime dataHoraOperacao;
	private ContaBancaria contaOrigem;
	
	public OperacaoFinanceira(String idTransacao, double valor, ContaBancaria contaOrigem) {
		super();
		this.idTransacao = idTransacao;
		this.valor = valor;
		this.contaOrigem = contaOrigem;
		this.dataHoraOperacao = LocalDateTime.now();
	}

	public double getValor() {
		return valor;
	}

	public ContaBancaria getContaOrigem() {
		return contaOrigem;
	}

	public LocalDateTime getDataHoraOperacao() {
		return dataHoraOperacao;
	}
	
	public abstract void executar() throws Exception;
	
	public String gerarComprovantePagamento() {
		return "--- COMPROVANTE DE OPERAÇÃO ---\n" +
			       "ID da Transação: " + this.idTransacao + "\n" +
			       "Conta de Origem: Ag " + this.contaOrigem.getNumeroAgencia() + " | CC " + this.contaOrigem.getNumeroConta() + "\n" +
			       "Valor: R$ " + this.valor + "\n" +
			       "Data e Hora: " + this.dataHoraOperacao;
	}
}
 