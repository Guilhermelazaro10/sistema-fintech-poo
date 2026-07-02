package br.ufc.fintech.models;

public abstract class Usuario {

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

    public boolean autenticar(String senha) {
        return this.senha.equals(senha);
    }

    public abstract String getDocumento();

    public abstract TipoConta getTipoConta();

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = validarTexto(endereco, "Endereco");
    }

    public String getIdUsuario() {
        return idUsuario;
    }

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getSenha() {
        return senha;
    }

    protected static String validarTexto(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " e obrigatorio.");
        }
        return valor.trim();
    }

    @Override
    public boolean equals(Object objeto) {
        if (this == objeto) {
            return true;
        }
        if (!(objeto instanceof Usuario)) {
            return false;
        }
        Usuario usuario = (Usuario) objeto;
        return idUsuario.equals(usuario.idUsuario);
    }

    @Override
    public int hashCode() {
        return idUsuario.hashCode();
    }
}
