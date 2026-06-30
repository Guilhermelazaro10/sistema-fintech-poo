package br.ufc.fintech.models;

import java.time.LocalDateTime;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.interfaces.Auditoria;

public final class TransferenciaPix extends OperacaoFinanceira implements Auditoria {

    private static final long serialVersionUID = -4697163426052905602L;

    private final String chavePixDestino;
    private final String bancoDestino;

    public TransferenciaPix(String idTransacao, double valor, ContaBancaria contaOrigem,
                            String chavePixDestino, String bancoDestino) throws TransacaoNaoAutorizadaException {
        super(idTransacao, valor, contaOrigem);
        this.chavePixDestino = validarTexto(chavePixDestino, "Chave Pix");
        this.bancoDestino = validarTexto(bancoDestino, "Banco destino");
    }

    // usado ao recarregar o historico do arquivo
    public TransferenciaPix(String idTransacao, double valor, ContaBancaria contaOrigem,
                            String chavePixDestino, String bancoDestino,
                            LocalDateTime dataHora, boolean executada) throws TransacaoNaoAutorizadaException {
        super(idTransacao, valor, contaOrigem, dataHora, executada);
        this.chavePixDestino = validarTexto(chavePixDestino, "Chave Pix");
        this.bancoDestino = validarTexto(bancoDestino, "Banco destino");
    }

    @Override
    public void executar() throws TransacaoNaoAutorizadaException {
        garantirNaoExecutada();
        if (!validarChavePix()) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: chave Pix invalida.");
        }
        if (getContaOrigem().getSaldo() < getValor()) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: Saldo insuficiente para realizar o Pix.");
        }
        getContaOrigem().sacar(getValor());
        marcarComoExecutada();
        registrarLogOperacao();
    }

    public boolean validarChavePix() {
        return chavePixDestino != null && !chavePixDestino.trim().isEmpty();
    }

    @Override
    public void registrarLogOperacao() {
        System.out.println("PIX REALIZADO - Valor: R$ " + getValor()
                + " | Chave Destino: " + chavePixDestino + " (" + bancoDestino + ")");
    }

    public String getChavePixDestino() {
        return chavePixDestino;
    }

    public String getBancoDestino() {
        return bancoDestino;
    }
}
