package br.ufc.fintech.models;

import java.time.LocalDateTime;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.interfaces.Auditoria;

public final class PagamentoDAS extends OperacaoFinanceira implements Auditoria {

    private static final long serialVersionUID = -6983128475171477206L;

    private final String mesReferencia;
    private final String cnpjPagador;
    private final String codigoBarras;

    public PagamentoDAS(String idTransacao, double valor, ContaBancaria contaOrigem,
                        String mesReferencia, String cnpjPagador, String codigoBarras)
            throws TransacaoNaoAutorizadaException {
        super(idTransacao, valor, contaOrigem);
        this.mesReferencia = validarTexto(mesReferencia, "Mes de referencia");
        this.cnpjPagador = validarTexto(cnpjPagador, "CNPJ pagador");
        this.codigoBarras = validarTexto(codigoBarras, "Codigo de barras");
    }

    // usado ao recarregar o historico do arquivo
    public PagamentoDAS(String idTransacao, double valor, ContaBancaria contaOrigem,
                        String mesReferencia, String cnpjPagador, String codigoBarras,
                        LocalDateTime dataHora, boolean executada) throws TransacaoNaoAutorizadaException {
        super(idTransacao, valor, contaOrigem, dataHora, executada);
        this.mesReferencia = validarTexto(mesReferencia, "Mes de referencia");
        this.cnpjPagador = validarTexto(cnpjPagador, "CNPJ pagador");
        this.codigoBarras = validarTexto(codigoBarras, "Codigo de barras");
    }

    @Override
    public void executar() throws TransacaoNaoAutorizadaException {
        garantirNaoExecutada();
        if (!(getContaOrigem().getTitular() instanceof UsuarioMEI mei)) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: DAS e exclusivo para titulares MEI.");
        }
        if (!mei.getCnpj().equals(cnpjPagador)) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: CNPJ pagador nao pertence ao titular ativo.");
        }
        if (getContaOrigem().getSaldo() < getValor()) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: Saldo insuficiente para pagar o DAS.");
        }
        getContaOrigem().sacar(getValor());
        marcarComoExecutada();
        registrarLogOperacao();
    }

    @Override
    public void registrarLogOperacao() {
        System.out.println("PAGAMENTO DAS REALIZADO - Valor: R$ " + getValor()
                + " | CNPJ: " + cnpjPagador + " | Ref: " + mesReferencia);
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
