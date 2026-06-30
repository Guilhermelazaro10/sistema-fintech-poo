package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import br.ufc.fintech.models.TipoConta;

class TipoContaTest {

    @Test
    void deveExporDescricoesLegiveis() {
        assertEquals("Conta Pessoal", TipoConta.PESSOAL.getDescricao());
        assertEquals("Conta Empresarial MEI", TipoConta.EMPRESARIAL_MEI.getDescricao());
    }

    @Test
    void devePossuirExatamenteDoisTipos() {
        assertEquals(2, TipoConta.values().length);
    }
}
