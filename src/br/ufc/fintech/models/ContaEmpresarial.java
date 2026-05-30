package br.ufc.fintech.models;

import br.ufc.fintech.interfaces.Auditoria;
import br.ufc.fintech.interfaces.Tributavel;
import br.ufc.fintech.exceptions.LimiteFaturamentoAnualExcedidoException;

public class ContaEmpresarial extends ContaBancaria implements Tributavel, Auditoria {

	private static final long serialVersionUID = 4046692821916704055L;
	private double faturamentoAnualAcumulado;
	private double limiteFaturamentoAnual = 81000.00;
	private boolean statusCNPJAtivo;
	
	public ContaEmpresarial(String numeroAgencia, String numeroConta, Usuario titular) {
		super(numeroAgencia, numeroConta, titular);
		
		this.faturamentoAnualAcumulado = 0.0;
		this.statusCNPJAtivo = true;
	}

	@Override
	public double calcularTaxaManutencao() {
		return 35.90;
	}
	
	public void registrarReceita(double valor) throws LimiteFaturamentoAnualExcedidoException {
		if (valor > 0) {
			if (this.faturamentoAnualAcumulado + valor > this.limiteFaturamentoAnual) {
				throw new LimiteFaturamentoAnualExcedidoException("Atenção: A transação excede o teto de faturamento anual de R$ 81.000,00!");
			}
			
			this.faturamentoAnualAcumulado += valor;
			depositar(valor);
		}
	}
	
	@Override
	public String gerarExtratoFiscal() {
		return "--- EXTRATO FISCAL MEI ---\n" +
			       "Status do CNPJ: " + (this.statusCNPJAtivo ? "Ativo" : "Inativo") + "\n" +
			       "Faturamento Acumulado: R$ " + this.faturamentoAnualAcumulado + "\n" +
			       "Margem Restante: R$ " + (this.limiteFaturamentoAnual - this.faturamentoAnualAcumulado);
	}
	
	@Override
	public void registrarLogOperacao() {
		System.out.println("Log: Operação corporativa registrada para " + getTitular().getNomeCompleto());
	}

	public double getFaturamentoAnualAcumulado() {
		return faturamentoAnualAcumulado;
	}

	public double getLimiteFaturamentoAnual() {
		return limiteFaturamentoAnual;
	}

	public boolean isStatusCNPJAtivo() {
		return statusCNPJAtivo;
	}
	
}