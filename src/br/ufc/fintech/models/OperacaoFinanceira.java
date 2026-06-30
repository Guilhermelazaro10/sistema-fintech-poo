package br.ufc.fintech.models;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;

public abstract class OperacaoFinanceira implements Serializable {

    private static final long serialVersionUID = -8422634801164811172L;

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
        this.idTransacao = validarTexto(idTransacao, "ID da transacao");
        ContaBancaria.validarValorPositivo(valor, "Operacao");
        this.valor = valor;
        this.contaOrigem = Objects.requireNonNull(contaOrigem, "Conta de origem e obrigatoria.");
        this.dataHoraOperacao = Objects.requireNonNull(dataHoraOperacao, "Data e hora sao obrigatorias.");
        this.executada = executada;
    }

    public abstract void executar() throws TransacaoNaoAutorizadaException;

    protected final void garantirNaoExecutada() throws TransacaoNaoAutorizadaException {
        if (executada) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: transacao ja executada.");
        }
    }

    protected final void marcarComoExecutada() {
        this.executada = true;
    }

    public final String getIdTransacao() {
        return idTransacao;
    }

    public final double getValor() {
        return valor;
    }

    public final ContaBancaria getContaOrigem() {
        return contaOrigem;
    }

    public final LocalDateTime getDataHora() {
        return dataHoraOperacao;
    }

    public final boolean isExecutada() {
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
