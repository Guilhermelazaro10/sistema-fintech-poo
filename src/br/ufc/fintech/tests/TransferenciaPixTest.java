package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.models.ContaPessoal;
import br.ufc.fintech.models.TransferenciaPix;
import br.ufc.fintech.models.UsuarioPessoaFisica;

class TransferenciaPixTest {

    private ContaPessoal conta;

    @BeforeEach
    void setUp() throws Exception {
        UsuarioPessoaFisica titular = new UsuarioPessoaFisica("U002", "Cliente Teste", "senha123", "CE",
                "111.111.111-11", "Analista");
        conta = new ContaPessoal("0001", "99999-P", titular, 500.0);
        conta.depositar(100.0);
    }

    @Test
    void deveExecutarPixComSucesso() throws Exception {
        TransferenciaPix pix = new TransferenciaPix("TX-1", 50.0, conta, "chave@teste.com", "Banco UFC");
        pix.executar();

        assertEquals(50.0, conta.getSaldo());
        assertTrue(pix.isExecutada());
    }

    @Test
    void deveBloquearPixSemSaldo() throws Exception {
        TransferenciaPix pixFalha = new TransferenciaPix("TX-2", 500.0, conta, "chave@teste.com", "Banco UFC");

        assertThrows(TransacaoNaoAutorizadaException.class, pixFalha::executar);
        assertEquals(100.0, conta.getSaldo());
    }

    @Test
    void deveBloquearPixComChaveVazia() {
        assertThrows(IllegalArgumentException.class, () -> new TransferenciaPix("TX-3", 10.0, conta, " ", "Banco UFC"));
    }

    @Test
    void deveValidarChavePixDeUmaTransferenciaValida() throws Exception {
        TransferenciaPix pix = new TransferenciaPix("TX-5", 10.0, conta, "chave@teste.com", "Banco UFC");

        assertTrue(pix.validarChavePix());
    }

    @Test
    void naoDeveExecutarMesmaTransacaoDuasVezes() throws Exception {
        TransferenciaPix pix = new TransferenciaPix("TX-4", 10.0, conta, "chave@teste.com", "Banco UFC");
        pix.executar();

        assertThrows(TransacaoNaoAutorizadaException.class, pix::executar);
        assertEquals(90.0, conta.getSaldo());
    }
}
