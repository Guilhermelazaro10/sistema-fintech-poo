package br.ufc.fintech.models;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;

public final class ContaPessoal extends ContaBancaria {

    private static final long serialVersionUID = 6163940088356059396L;

    private double limiteChequeEspecial;

    public ContaPessoal(String numeroAgencia, String numeroConta, Usuario titular, double limiteChequeEspecial) {
        super(numeroAgencia, numeroConta, titular);
        if (limiteChequeEspecial < 0) {
            throw new IllegalArgumentException("Limite do cheque especial nao pode ser negativo.");
        }
        this.limiteChequeEspecial = limiteChequeEspecial;
    }

    // reconstrucao a partir do arquivo (com o saldo salvo)
    public static ContaPessoal restaurar(String numeroAgencia, String numeroConta, Usuario titular,
                                         double limiteChequeEspecial, double saldo) {
        ContaPessoal conta = new ContaPessoal(numeroAgencia, numeroConta, titular, limiteChequeEspecial);
        conta.restaurarSaldo(saldo);
        return conta;
    }

    @Override
    public double calcularTaxaManutencao() {
        return 15.50;
    }

    public void renderJurosMensais(double taxa) throws TransacaoNaoAutorizadaException {
        if (taxa <= 0) {
            throw new IllegalArgumentException("Taxa de rendimento deve ser positiva.");
        }
        depositar(getSaldo() * taxa);
    }

    public void utilizarChequeEspecial(double valor) throws TransacaoNaoAutorizadaException {
        validarValorPositivo(valor, "Cheque especial");
        if (valor > limiteChequeEspecial) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: valor acima do limite de cheque especial.");
        }
        this.limiteChequeEspecial -= valor;
        depositar(valor);
    }

    public double getLimiteChequeEspecial() {
        return limiteChequeEspecial;
    }
}
