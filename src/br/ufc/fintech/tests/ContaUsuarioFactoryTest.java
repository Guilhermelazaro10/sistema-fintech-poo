package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.ContaPessoal;
import br.ufc.fintech.models.UsuarioMEI;
import br.ufc.fintech.models.UsuarioPessoaFisica;
import br.ufc.fintech.system.ContaUsuarioFactory;

class ContaUsuarioFactoryTest {

    @Test
    void deveCriarContaPessoaFisicaConsistente() {
        ContaUsuarioFactory.CadastroConta cadastro = ContaUsuarioFactory.criarPessoaFisica(
                "Maria Silva", "senha123", "Fortaleza/CE", "123.456.789-00", "Analista");

        assertInstanceOf(UsuarioPessoaFisica.class, cadastro.usuario());
        assertInstanceOf(ContaPessoal.class, cadastro.conta());
        assertEquals(cadastro.usuario(), cadastro.conta().getTitular());
        assertEquals(ContaUsuarioFactory.AGENCIA_PADRAO, cadastro.conta().getNumeroAgencia());
        assertTrue(cadastro.conta().getNumeroConta().endsWith("-P"));
    }

    @Test
    void deveCriarContaMeiConsistente() {
        ContaUsuarioFactory.CadastroConta cadastro = ContaUsuarioFactory.criarMEI(
                "Carlos Souza", "senha123", "Fortaleza/CE", "12.345.678/0001-90", "Carlos Tech");

        assertInstanceOf(UsuarioMEI.class, cadastro.usuario());
        assertInstanceOf(ContaEmpresarial.class, cadastro.conta());
        assertEquals(cadastro.usuario(), cadastro.conta().getTitular());
        assertTrue(cadastro.conta().getNumeroConta().endsWith("-X"));
    }
}
