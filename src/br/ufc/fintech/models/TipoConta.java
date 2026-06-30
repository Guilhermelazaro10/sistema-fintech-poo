package br.ufc.fintech.models;

public enum TipoConta {
    PESSOAL("Conta Pessoal"),
    EMPRESARIAL_MEI("Conta Empresarial MEI");

    private final String descricao;

    TipoConta(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
