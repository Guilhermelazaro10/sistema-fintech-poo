package br.ufc.fintech.models;

import java.time.LocalDateTime;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;

public abstract class OperacaoFinanceira {

    private final String idTransacao;
    private final double valor;
    private final LocalDateTime dataHoraOperacao;
    private final ContaBancaria contaOrigem;
    private boolean executada;

    protected OperacaoFinanceira(String idTransacao, double valor, ContaBancaria contaOrigem)
            throws TransacaoNaoAutorizadaException {
        this(idTransacao, valor, contaOrigem, LocalDateTime.now(), false);
    }

    // usado ao recarregar o historico do arquivo
    protected OperacaoFinanceira(String idTransacao, double valor, ContaBancaria contaOrigem,
                                 LocalDateTime dataHoraOperacao, boolean executada)
            throws TransacaoNaoAutorizadaException {
        if (valor <= 0) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: informe um valor maior que zero.");
        }
        if (contaOrigem == null) {
            throw new IllegalArgumentException("Conta de origem e obrigatoria.");
        }
        if (dataHoraOperacao == null) {
            throw new IllegalArgumentException("Data e hora sao obrigatorias.");
        }
        this.idTransacao = validarTexto(idTransacao, "ID da transacao");
        this.valor = valor;
        this.contaOrigem = contaOrigem;
        this.dataHoraOperacao = dataHoraOperacao;
        this.executada = executada;
    }

    public abstract void executar() throws TransacaoNaoAutorizadaException;

    protected void garantirNaoExecutada() throws TransacaoNaoAutorizadaException {
        if (executada) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: transacao ja executada.");
        }
    }

    protected void marcarComoExecutada() {
        this.executada = true;
    }

    public String getIdTransacao() {
        return idTransacao;
    }

    public double getValor() {
        return valor;
    }

    public ContaBancaria getContaOrigem() {
        return contaOrigem;
    }

    public LocalDateTime getDataHora() {
        return dataHoraOperacao;
    }

    public boolean isExecutada() {
        return executada;
    }

    public String gerarComprovantePagamento() {
        return "--- COMPROVANTE DE OPERACAO ---\n" +
                "ID da Transacao: " + idTransacao + "\n" +
                "Conta de Origem: Ag " + contaOrigem.getNumeroAgencia() + " | CC " + contaOrigem.getNumeroConta() + "\n" +
                "Valor: R$ " + valor + "\n" +
                "Data e Hora: " + dataHoraOperacao;
    }

    protected static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " e obrigatorio.");
        }
        return valor.trim();
    }
}
