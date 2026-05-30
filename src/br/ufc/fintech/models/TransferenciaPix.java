package br.ufc.fintech.models;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.interfaces.Auditoria;

public class TransferenciaPix extends OperacaoFinanceira implements Auditoria {

	private static final long serialVersionUID = -4697163426052905602L;
	private String chavePixDestino;
	private String bancoDestino;
	
	public TransferenciaPix(String idTransacao, double valor, ContaBancaria contaOrigem, String chavePixDestino, String bancoDestino) {
		super(idTransacao, valor, contaOrigem);
		this.chavePixDestino = chavePixDestino;
		this.bancoDestino = bancoDestino;
	}

	@Override
	public void executar() throws Exception {
		if (!validarChavePix()) {
			throw new TransacaoNaoAutorizadaException("Operação cancelada: Chave Pix inválida.");
		}

		if (getContaOrigem().getSaldo() < getValor()) {
			throw new TransacaoNaoAutorizadaException("Operação cancelada: Saldo insuficiente para realizar o Pix.");
		}
		
		getContaOrigem().sacar(getValor());
		
		registrarLogOperacao();
	}
	
	@Override
	public void registrarLogOperacao() {
		System.out.println("PIX REALIZADO - Valor: R$ " + getValor() + " | Chave Destino: " + this.chavePixDestino + " (" + this.bancoDestino + ")");
	}
	
	public boolean validarChavePix() {
		return this.chavePixDestino != null && !this.chavePixDestino.trim().isEmpty();
		
	}
	
	public String getChavePixDestino() {
		return chavePixDestino;
	}

	public String getBancoDestino() {
		return bancoDestino;
	}
}