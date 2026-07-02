package br.ufc.fintech.models;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;

public abstract class ContaBancaria {

    private final String numeroAgencia;
    private final String numeroConta;
    private final Usuario titular;
    private double saldo;

    protected ContaBancaria(String numeroAgencia, String numeroConta, Usuario titular) {
        if (titular == null) {
            throw new IllegalArgumentException("Titular da conta e obrigatorio.");
        }
        this.numeroAgencia = validarTexto(numeroAgencia, "Numero da agencia");
        this.numeroConta = validarTexto(numeroConta, "Numero da conta");
        this.titular = titular;
        this.saldo = 0.0;
    }

    public void depositar(double valor) throws TransacaoNaoAutorizadaException {
        validarValorPositivo(valor, "Deposito");
        this.saldo += valor;
    }

    public void sacar(double valor) throws TransacaoNaoAutorizadaException {
        validarValorPositivo(valor, "Saque");
        if (saldo < valor) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: Saldo insuficiente.");
        }
        this.saldo -= valor;
    }

    public double getSaldo() {
        return saldo;
    }

    public Usuario getTitular() {
        return titular;
    }

    public String getNumeroAgencia() {
        return numeroAgencia;
    }

    public String getNumeroConta() {
        return numeroConta;
    }

    public abstract double calcularTaxaManutencao();

    // usado ao recarregar as contas do arquivo
    protected void restaurarSaldo(double saldo) {
        if (saldo < 0) {
            throw new IllegalArgumentException("Saldo restaurado nao pode ser negativo.");
        }
        this.saldo = saldo;
    }

    protected static void validarValorPositivo(double valor, String operacao) throws TransacaoNaoAutorizadaException {
        if (valor <= 0) {
            throw new TransacaoNaoAutorizadaException(operacao + " cancelado: informe um valor maior que zero.");
        }
    }

    protected static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " e obrigatorio.");
        }
        return valor.trim();
    }
}
