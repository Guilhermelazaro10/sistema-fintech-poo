package br.ufc.fintech.models;

import java.io.Serializable;
import java.util.Objects;

public abstract class Usuario implements Serializable {

    private static final long serialVersionUID = 4237985598699995586L;

    private final String idUsuario;
    private final String nomeCompleto;
    private final String senha;
    private String endereco;

    protected Usuario(String idUsuario, String nomeCompleto, String senha, String endereco) {
        this.idUsuario = validarTexto(idUsuario, "ID do usuario");
        this.nomeCompleto = validarTexto(nomeCompleto, "Nome completo");
        this.senha = validarTexto(senha, "Senha");
        this.endereco = validarTexto(endereco, "Endereco");
    }

    public final boolean autenticar(String senha) {
        return this.senha.equals(senha);
    }

    public abstract String getDocumento();

    public abstract TipoConta getTipoConta();

    public final String getEndereco() {
        return endereco;
    }

    public final void setEndereco(String endereco) {
        this.endereco = validarTexto(endereco, "Endereco");
    }

    public final String getIdUsuario() {
        return idUsuario;
    }

    public final String getNomeCompleto() {
        return nomeCompleto;
    }

    public final String getSenha() {
        return senha;
    }

    protected static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " e obrigatorio.");
        }
        return valor.trim();
    }

    @Override
    public final boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Usuario usuario)) {
            return false;
        }
        return idUsuario.equals(usuario.idUsuario);
    }

    @Override
    public final int hashCode() {
        return Objects.hash(idUsuario);
    }
}
