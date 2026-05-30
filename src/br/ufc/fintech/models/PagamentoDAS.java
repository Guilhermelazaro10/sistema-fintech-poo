package br.ufc.fintech.models;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.interfaces.Auditoria;

public class PagamentoDAS extends OperacaoFinanceira implements Auditoria {

	private static final long serialVersionUID = -6983128475171477206L;
	private String mesReferencia;
	private String cnpjPagador;
	private String codigoBarras;
	
	public PagamentoDAS(String idTransacao, double valor, ContaBancaria contaOrigem, String mesReferencia, String cnpjPagador, String codigoBarras) {
		super(idTransacao, valor, contaOrigem);
		this.mesReferencia = mesReferencia;
		this.cnpjPagador = cnpjPagador;
		this.codigoBarras = codigoBarras;
	}

	@Override
	public void executar() throws Exception {

		if (!validarCodigoBarras()) {
			throw new TransacaoNaoAutorizadaException("Operação cancelada: Código de barras inválido.");
		}
		
		if (getContaOrigem().getSaldo() < getValor()) {
			throw new TransacaoNaoAutorizadaException("Operação cancelada: Saldo insuficiente para pagar o DAS.");
		}
		
		getContaOrigem().sacar(getValor());
		
		registrarLogOperacao();
	}
	
	@Override
	public void registrarLogOperacao() {
		System.out.println("PAGAMENTO DAS REALIZADO - Valor: R$ " + getValor() + " | CNPJ: " + this.cnpjPagador + " | Ref: " + this.mesReferencia);
	}
	
	public boolean validarCodigoBarras() {
		return this.codigoBarras != null && !this.codigoBarras.trim().isEmpty();
	}

	public String getMesReferencia() {
		return mesReferencia;
	}

	public String getCnpjPagador() {
		return cnpjPagador;
	}

	public String getCodigoBarras() {
		return codigoBarras;
	}

}
