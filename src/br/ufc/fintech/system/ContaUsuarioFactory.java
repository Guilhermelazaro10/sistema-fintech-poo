package br.ufc.fintech.system;

import java.time.LocalDate;

import br.ufc.fintech.models.ContaBancaria;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.ContaPessoal;
import br.ufc.fintech.models.TipoConta;
import br.ufc.fintech.models.Usuario;
import br.ufc.fintech.models.UsuarioMEI;
import br.ufc.fintech.models.UsuarioPessoaFisica;

public final class ContaUsuarioFactory {

    public static final String AGENCIA_PADRAO = "0001";

    private ContaUsuarioFactory() {
    }

    public static CadastroConta criarPessoaFisica(String nomeCompleto, String senha, String endereco,
                                                  String cpf, String ocupacaoPrincipal) {
        UsuarioPessoaFisica usuario = new UsuarioPessoaFisica(gerarIdUsuario(), nomeCompleto, senha, endereco,
                cpf, ocupacaoPrincipal);
        ContaPessoal conta = new ContaPessoal(AGENCIA_PADRAO, gerarNumeroConta(TipoConta.PESSOAL), usuario, 500.00);
        return new CadastroConta(usuario, conta);
    }

    public static CadastroConta criarMEI(String nomeCompleto, String senha, String endereco,
                                         String cnpj, String nomeFantasia) {
        UsuarioMEI usuario = new UsuarioMEI(gerarIdUsuario(), nomeCompleto, senha, endereco,
                cnpj, nomeFantasia, LocalDate.now());
        ContaEmpresarial conta = new ContaEmpresarial(AGENCIA_PADRAO, gerarNumeroConta(TipoConta.EMPRESARIAL_MEI), usuario);
        return new CadastroConta(usuario, conta);
    }

    private static String gerarIdUsuario() {
        return "U" + System.currentTimeMillis();
    }

    private static String gerarNumeroConta(TipoConta tipoConta) {
        String sufixo = tipoConta == TipoConta.PESSOAL ? "P" : "X";
        long numero = Math.abs(System.nanoTime() % 100000);
        return String.format("%05d-%s", numero, sufixo);
    }

    public record CadastroConta(Usuario usuario, ContaBancaria conta) {
    }
}
