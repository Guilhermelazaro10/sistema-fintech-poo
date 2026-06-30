package br.ufc.fintech.models;

import java.io.Serializable;
import java.util.Objects;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;

public abstract class ContaBancaria implements Serializable {

    private static final long serialVersionUID = 3180005298951366841L;

    private final String numeroAgencia;
    private final String numeroConta;
    private final Usuario titular;
    private double saldo;

    protected ContaBancaria(String numeroAgencia, String numeroConta, Usuario titular) {
        this.numeroAgencia = validarTexto(numeroAgencia, "Numero da agencia");
        this.numeroConta = validarTexto(numeroConta, "Numero da conta");
        this.titular = Objects.requireNonNull(titular, "Titular da conta e obrigatorio.");
        this.saldo = 0.00;
    }

    public final void depositar(double valor) throws TransacaoNaoAutorizadaException {
        validarValorPositivo(valor, "Deposito");
        this.saldo += valor;
    }

    public final void sacar(double valor) throws TransacaoNaoAutorizadaException {
        validarValorPositivo(valor, "Saque");
        if (saldo < valor) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: Saldo insuficiente.");
        }
        this.saldo -= valor;
    }

    public final double getSaldo() {
        return saldo;
    }

    public final Usuario getTitular() {
        return titular;
    }

    public final String getNumeroAgencia() {
        return numeroAgencia;
    }

    public final String getNumeroConta() {
        return numeroConta;
    }

    public abstract double calcularTaxaManutencao();

    protected final void restaurarSaldo(double saldo) {
        if (saldo < 0) {
            throw new IllegalArgumentException("Saldo restaurado nao pode ser negativo.");
        }
        this.saldo = saldo;
    }

    protected static void validarValorPositivo(double valor, String operacao) throws TransacaoNaoAutorizadaException {
        if (Double.isNaN(valor) || Double.isInfinite(valor) || valor <= 0) {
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
