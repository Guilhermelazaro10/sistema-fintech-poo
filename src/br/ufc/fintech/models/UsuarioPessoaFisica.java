package br.ufc.fintech.models;

public class UsuarioPessoaFisica extends Usuario {

	private static final long serialVersionUID = 4939395465409582148L;
	private String cpf;
	private String ocupacaoPrincipal;
	
	public UsuarioPessoaFisica(String idUsuario, String nomeCompleto, String senhaHash, String endereco, String cpf, String ocupacaoPrincipal) {
		super(idUsuario, nomeCompleto, senhaHash, endereco);
		
		this.cpf = cpf;
		this.ocupacaoPrincipal = ocupacaoPrincipal;
	}

	public String getCpf() {
		return cpf;
	}
	
	public String getOcupacaoPrincipal() {
		return ocupacaoPrincipal;
	}

	public void atualizarOcupacao(String novaOcupacao) {
		this.ocupacaoPrincipal = novaOcupacao;
	}

}
