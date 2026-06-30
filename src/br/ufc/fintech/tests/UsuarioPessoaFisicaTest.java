package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import br.ufc.fintech.models.TipoConta;
import br.ufc.fintech.models.UsuarioPessoaFisica;

class UsuarioPessoaFisicaTest {

    private UsuarioPessoaFisica criarValido() {
        return new UsuarioPessoaFisica("U1", "Maria Silva", "senha123", "Fortaleza/CE",
                "123.456.789-00", "Analista");
    }

    @Test
    void deveExporDadosBasicos() {
        UsuarioPessoaFisica usuario = criarValido();

        assertEquals("Maria Silva", usuario.getNomeCompleto());
        assertEquals("123.456.789-00", usuario.getCpf());
        assertEquals("123.456.789-00", usuario.getDocumento());
        assertEquals(TipoConta.PESSOAL, usuario.getTipoConta());
    }

    @Test
    void deveAutenticarComSenhaCorreta() {
        UsuarioPessoaFisica usuario = criarValido();

        assertTrue(usuario.autenticar("senha123"));
        assertFalse(usuario.autenticar("errada"));
    }

    @Test
    void deveAtualizarOcupacaoEEndereco() {
        UsuarioPessoaFisica usuario = criarValido();

        usuario.atualizarOcupacao("Gerente");
        usuario.setEndereco("Sobral/CE");

        assertEquals("Gerente", usuario.getOcupacaoPrincipal());
        assertEquals("Sobral/CE", usuario.getEndereco());
    }

    @Test
    void deveRejeitarCpfVazio() {
        assertThrows(IllegalArgumentException.class, () ->
                new UsuarioPessoaFisica("U2", "Joao", "senha", "CE", "  ", "Estudante"));
    }
}
