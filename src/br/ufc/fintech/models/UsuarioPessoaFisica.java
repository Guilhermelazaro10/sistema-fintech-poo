package br.ufc.fintech.models;

public final class UsuarioPessoaFisica extends Usuario {

    private static final long serialVersionUID = 4939395465409582148L;

    private final String cpf;
    private String ocupacaoPrincipal;

    public UsuarioPessoaFisica(String idUsuario, String nomeCompleto, String senha, String endereco,
                               String cpf, String ocupacaoPrincipal) {
        super(idUsuario, nomeCompleto, senha, endereco);
        this.cpf = validarTexto(cpf, "CPF");
        this.ocupacaoPrincipal = validarTexto(ocupacaoPrincipal, "Ocupacao principal");
    }

    @Override
    public String getDocumento() {
        return cpf;
    }

    @Override
    public TipoConta getTipoConta() {
        return TipoConta.PESSOAL;
    }

    public String getCpf() {
        return cpf;
    }

    public String getOcupacaoPrincipal() {
        return ocupacaoPrincipal;
    }

    public void atualizarOcupacao(String novaOcupacao) {
        this.ocupacaoPrincipal = validarTexto(novaOcupacao, "Nova ocupacao");
    }
}
