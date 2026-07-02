package br.ufc.fintech.models;

import br.ufc.fintech.exceptions.LimiteFaturamentoAnualExcedidoException;
import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.interfaces.Auditoria;
import br.ufc.fintech.interfaces.Tributavel;

public class ContaEmpresarial extends ContaBancaria implements Tributavel, Auditoria {

    private static final double LIMITE_FATURAMENTO_ANUAL_PADRAO = 81000.00;

    private double faturamentoAnualAcumulado;
    private final double limiteFaturamentoAnual;
    private boolean statusCNPJAtivo;

    public ContaEmpresarial(String numeroAgencia, String numeroConta, Usuario titular) {
        this(numeroAgencia, numeroConta, titular, LIMITE_FATURAMENTO_ANUAL_PADRAO);
    }

    public ContaEmpresarial(String numeroAgencia, String numeroConta, Usuario titular, double limiteFaturamentoAnual) {
        super(numeroAgencia, numeroConta, titular);
        if (!(titular instanceof UsuarioMEI)) {
            throw new IllegalArgumentException("Conta empresarial exige titular MEI.");
        }
        if (limiteFaturamentoAnual <= 0) {
            throw new IllegalArgumentException("Limite de faturamento anual deve ser positivo.");
        }
        this.limiteFaturamentoAnual = limiteFaturamentoAnual;
        this.faturamentoAnualAcumulado = 0.0;
        this.statusCNPJAtivo = true;
    }

    // reconstrucao a partir do arquivo (saldo, faturamento e status)
    public static ContaEmpresarial restaurar(String numeroAgencia, String numeroConta, Usuario titular,
                                             double limiteFaturamentoAnual, double saldo,
                                             double faturamentoAnualAcumulado, boolean statusCNPJAtivo) {
        ContaEmpresarial conta = new ContaEmpresarial(numeroAgencia, numeroConta, titular, limiteFaturamentoAnual);
        conta.restaurarSaldo(saldo);
        conta.faturamentoAnualAcumulado = faturamentoAnualAcumulado;
        conta.statusCNPJAtivo = statusCNPJAtivo;
        return conta;
    }

    @Override
    public double calcularTaxaManutencao() {
        return 35.90;
    }

    public void registrarReceita(double valor)
            throws LimiteFaturamentoAnualExcedidoException, TransacaoNaoAutorizadaException {
        if (valor <= 0) {
            throw new TransacaoNaoAutorizadaException("Receita cancelada: informe um valor maior que zero.");
        }
        if (faturamentoAnualAcumulado + valor > limiteFaturamentoAnual) {
            throw new LimiteFaturamentoAnualExcedidoException(
                    "Atencao: a transacao excede o teto de faturamento anual de R$ 81.000,00.");
        }

        faturamentoAnualAcumulado += valor;
        depositar(valor);
    }

    @Override
    public String gerarExtratoFiscal() {
        return "--- EXTRATO FISCAL MEI ---\n" +
                "Status do CNPJ: " + (statusCNPJAtivo ? "Ativo" : "Inativo") + "\n" +
                "Faturamento Acumulado: R$ " + faturamentoAnualAcumulado + "\n" +
                "Margem Restante: R$ " + (limiteFaturamentoAnual - faturamentoAnualAcumulado);
    }

    @Override
    public void registrarLogOperacao() {
        System.out.println("Log: operacao corporativa registrada para " + getTitular().getNomeCompleto());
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

    public void alterarStatusCNPJ(boolean statusCNPJAtivo) {
        this.statusCNPJAtivo = statusCNPJAtivo;
    }
}
