package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.ufc.fintech.exceptions.LimiteFaturamentoAnualExcedidoException;
import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.UsuarioMEI;
import br.ufc.fintech.models.UsuarioPessoaFisica;

class ContaEmpresarialTest {

    private ContaEmpresarial conta;

    @BeforeEach
    void setUp() {
        UsuarioMEI titular = new UsuarioMEI("U001", "Guilherme Lazaro", "senha123", "CE",
                "12.345.678/0001-90", "Tech Solucoes", LocalDate.now());
        conta = new ContaEmpresarial("0001", "12345-X", titular);
    }

    @Test
    void deveRegistrarReceitaComSucesso() throws Exception {
        conta.registrarReceita(5000.0);

        assertEquals(5000.0, conta.getSaldo());
        assertEquals(5000.0, conta.getFaturamentoAnualAcumulado());
    }

    @Test
    void deveBloquearReceitaAcimaDoLimiteAnual() {
        assertThrows(LimiteFaturamentoAnualExcedidoException.class, () -> conta.registrarReceita(85000.0));
        assertEquals(0.0, conta.getSaldo());
    }

    @Test
    void deveBloquearReceitaNegativa() {
        assertThrows(TransacaoNaoAutorizadaException.class, () -> conta.registrarReceita(-10.0));
        assertEquals(0.0, conta.getSaldo());
    }

    @Test
    void deveExigirTitularMeiParaContaEmpresarial() {
        UsuarioPessoaFisica pf = new UsuarioPessoaFisica("U002", "Cliente PF", "senha", "CE",
                "000.000.000-00", "Estudante");

        assertThrows(IllegalArgumentException.class, () -> new ContaEmpresarial("0001", "99999-X", pf));
    }

    @Test
    void deveCalcularTaxaDeManutencao() {
        assertEquals(35.90, conta.calcularTaxaManutencao());
    }

    @Test
    void deveGerarExtratoFiscalComFaturamento() throws Exception {
        conta.registrarReceita(5000.0);

        String extrato = conta.gerarExtratoFiscal();

        assertTrue(extrato.contains("Ativo"));
        assertTrue(extrato.contains("5000"));
    }

    @Test
    void deveAlterarStatusDoCnpj() {
        conta.alterarStatusCNPJ(false);

        assertFalse(conta.isStatusCNPJAtivo());
    }
}
