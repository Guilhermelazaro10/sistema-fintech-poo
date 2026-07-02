package br.ufc.fintech.exceptions;

public class TransacaoNaoAutorizadaException extends Exception {

    public TransacaoNaoAutorizadaException(String mensagem) {
        super(mensagem);
    }
}
