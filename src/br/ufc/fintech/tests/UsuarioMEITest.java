package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import br.ufc.fintech.models.TipoConta;
import br.ufc.fintech.models.UsuarioMEI;

class UsuarioMEITest {

    private UsuarioMEI criarValido(LocalDate dataFormalizacao) {
        return new UsuarioMEI("U10", "Carlos Souza", "senha123", "Fortaleza/CE",
                "12.345.678/0001-90", "Carlos Tech", dataFormalizacao);
    }

    @Test
    void deveExporDadosBasicos() {
        UsuarioMEI usuario = criarValido(LocalDate.now());

        assertEquals("12.345.678/0001-90", usuario.getCnpj());
        assertEquals("12.345.678/0001-90", usuario.getDocumento());
        assertEquals("Carlos Tech", usuario.getNomeFantasia());
        assertEquals(TipoConta.EMPRESARIAL_MEI, usuario.getTipoConta());
    }

    @Test
    void deveCalcularTempoDeFormalizacaoEmAnos() {
        UsuarioMEI usuario = criarValido(LocalDate.now().minusYears(3));

        assertEquals(3, usuario.getTempoFormalizacao());
    }

    @Test
    void deveAutenticarComSenhaCorreta() {
        UsuarioMEI usuario = criarValido(LocalDate.now());

        assertTrue(usuario.autenticar("senha123"));
    }

    @Test
    void deveRejeitarCnpjVazio() {
        assertThrows(IllegalArgumentException.class, () ->
                new UsuarioMEI("U11", "Ana", "senha", "CE", "", "Loja Ana", LocalDate.now()));
    }
}
