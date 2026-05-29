package br.ufc.fintech.models;

public abstract class Usuario {

	private String idUsuario;
	private String nomeCompleto;
	private String senhaHash;
	private String endereco;
	
	public Usuario(String idUsuario, String nomeCompleto, String senhaHash, String endereco) {
		super();
		this.idUsuario = idUsuario;
		this.nomeCompleto = nomeCompleto;
		this.senhaHash = senhaHash;
		this.endereco = endereco;
	}
	
	public boolean autenticar(String senha) {
		return this.senhaHash.equals(senha);
	}

	public String getEndereco() {
		return endereco;
	}

	public void setEndereco(String endereco) {
		this.endereco = endereco;
	}

	public String getIdUsuario() {
		return idUsuario;
	}

	public String getNomeCompleto() {
		return nomeCompleto;
	}
	
	
}
