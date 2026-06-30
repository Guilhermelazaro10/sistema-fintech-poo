package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.models.ContaPessoal;
import br.ufc.fintech.models.UsuarioPessoaFisica;

class ContaPessoalTest {

    private ContaPessoal conta;

    @BeforeEach
    void setUp() {
        UsuarioPessoaFisica titular = new UsuarioPessoaFisica("U100", "Cliente PF", "senha", "Fortaleza",
                "123.456.789-00", "Desenvolvedor");
        conta = new ContaPessoal("0001", "10000-P", titular, 300.0);
    }

    @Test
    void deveDepositarValorValido() throws Exception {
        conta.depositar(250.0);

        assertEquals(250.0, conta.getSaldo());
    }

    @Test
    void deveBloquearDepositoNegativo() {
        assertThrows(TransacaoNaoAutorizadaException.class, () -> conta.depositar(-1.0));
        assertEquals(0.0, conta.getSaldo());
    }

    @Test
    void deveBloquearSaqueSemSaldo() {
        assertThrows(TransacaoNaoAutorizadaException.class, () -> conta.sacar(50.0));
        assertEquals(0.0, conta.getSaldo());
    }

    @Test
    void deveCalcularTaxaDeManutencao() {
        assertEquals(15.50, conta.calcularTaxaManutencao());
    }

    @Test
    void deveRenderJurosMensais() throws Exception {
        conta.depositar(100.0);

        conta.renderJurosMensais(0.01);

        assertEquals(101.0, conta.getSaldo());
    }

    @Test
    void deveRejeitarTaxaDeJurosInvalida() {
        assertThrows(IllegalArgumentException.class, () -> conta.renderJurosMensais(0.0));
    }

    @Test
    void deveUtilizarChequeEspecialDentroDoLimite() throws Exception {
        conta.utilizarChequeEspecial(100.0);

        assertEquals(100.0, conta.getSaldo());
        assertEquals(200.0, conta.getLimiteChequeEspecial());
    }

    @Test
    void deveBloquearChequeEspecialAcimaDoLimite() {
        assertThrows(TransacaoNaoAutorizadaException.class, () -> conta.utilizarChequeEspecial(301.0));
        assertEquals(300.0, conta.getLimiteChequeEspecial());
    }
}
