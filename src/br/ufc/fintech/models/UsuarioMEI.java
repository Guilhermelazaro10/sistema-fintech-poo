package br.ufc.fintech.models;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;

public final class UsuarioMEI extends Usuario {

    private static final long serialVersionUID = 1032206466507573023L;

    private final String cnpj;
    private final String nomeFantasia;
    private final LocalDate dataFormalizacao;

    public UsuarioMEI(String idUsuario, String nomeCompleto, String senha, String endereco,
                      String cnpj, String nomeFantasia, LocalDate dataFormalizacao) {
        super(idUsuario, nomeCompleto, senha, endereco);
        this.cnpj = validarTexto(cnpj, "CNPJ");
        this.nomeFantasia = validarTexto(nomeFantasia, "Nome fantasia");
        this.dataFormalizacao = Objects.requireNonNull(dataFormalizacao, "Data de formalizacao e obrigatoria.");
    }

    @Override
    public String getDocumento() {
        return cnpj;
    }

    @Override
    public TipoConta getTipoConta() {
        return TipoConta.EMPRESARIAL_MEI;
    }

    public String getCnpj() {
        return cnpj;
    }

    public String getNomeFantasia() {
        return nomeFantasia;
    }

    public LocalDate getDataFormalizacao() {
        return dataFormalizacao;
    }

    public int getTempoFormalizacao() {
        return Period.between(dataFormalizacao, LocalDate.now()).getYears();
    }
}
