package br.ufc.fintech.models;

import java.io.Serializable;

public abstract class ContaBancaria implements Serializable {

	private static final long serialVersionUID = 3180005298951366841L;
	private String numeroAgencia;
	private String numeroConta;
	private double saldo;
	private Usuario titular;
	public ContaBancaria(String numeroAgencia, String numeroConta, Usuario titular) {
		this.numeroAgencia = numeroAgencia;
		this.numeroConta = numeroConta;
		this.saldo = 0.00;
		this.titular = titular;
	}
	
	public void depositar(double valor) {
		if (valor > 0) {
			this.saldo += valor;
		}
	}
	
	public void sacar(double valor) {
		if (valor > 0 && this.saldo >= valor) {
			this.saldo -= valor;
		}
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
	
}
