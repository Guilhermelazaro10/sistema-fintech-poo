package br.ufc.fintech.exceptions;

public class TransacaoNaoAutorizadaException extends Exception {
	
	private static final long serialVersionUID = 1L;

	public TransacaoNaoAutorizadaException(String mensagem) {
		super(mensagem);
	}

	
}
