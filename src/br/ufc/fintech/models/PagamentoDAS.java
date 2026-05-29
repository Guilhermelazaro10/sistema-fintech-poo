package br.ufc.fintech.models;	
import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;

public class PagamentoDAS extends OperacaoFinanceira{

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
