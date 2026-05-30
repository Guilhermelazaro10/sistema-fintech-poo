package br.ufc.fintech.models;

public class ContaPessoal extends ContaBancaria {

	private static final long serialVersionUID = 6163940088356059396L;
	private double limiteChequeEspecial;
	
	public ContaPessoal(String numeroAgencia, String numeroConta, Usuario titular, double limiteChequeEspecial) {
		super(numeroAgencia, numeroConta, titular);
		
		this.limiteChequeEspecial = limiteChequeEspecial;
	}

	@Override
	public double calcularTaxaManutencao() {
		return 15.50;
	}
	
	public void renderJurosMensais(double taxa) {
		double rendimento = getSaldo() * taxa;
		depositar(rendimento);
	}
	
	public void utilizarChequeEspecial(double valor) {
		if (valor > 0 && valor <= limiteChequeEspecial) {
			this.limiteChequeEspecial -= valor;
			depositar(valor);
		}
	}

	public double getLimiteChequeEspecial() {
		return limiteChequeEspecial;
	}

}
