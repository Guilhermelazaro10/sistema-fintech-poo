package br.ufc.fintech.models;
import java.time.LocalDate;

public class UsuarioMEI extends Usuario {

	private static final long serialVersionUID = 1032206466507573023L;
	private String cnpj;
	private String nomeFantasia;
	private LocalDate dataFormalizacao;
	
	public UsuarioMEI(String idUsuario, String nomeCompleto, String senhaHash, String endereco, String cnpj, String nomeFantasia, LocalDate dataFormalizacao) {
		super(idUsuario, nomeCompleto, senhaHash, endereco);
		
		this.cnpj = cnpj;
		this.nomeFantasia = nomeFantasia;
		this.dataFormalizacao = dataFormalizacao;
				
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

}
