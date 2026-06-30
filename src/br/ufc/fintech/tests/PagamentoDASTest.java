package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.ContaPessoal;
import br.ufc.fintech.models.PagamentoDAS;
import br.ufc.fintech.models.UsuarioMEI;
import br.ufc.fintech.models.UsuarioPessoaFisica;

class PagamentoDASTest {

    @Test
    void devePagarDasParaContaMei() throws Exception {
        UsuarioMEI mei = new UsuarioMEI("U200", "Empreendedor", "senha", "CE",
                "11.111.111/0001-11", "Loja UFC", LocalDate.now());
        ContaEmpresarial conta = new ContaEmpresarial("0001", "20000-X", mei);
        conta.depositar(100.0);

        PagamentoDAS das = new PagamentoDAS("TX-DAS-1", 70.0, conta, "05/2026", mei.getCnpj(), "123456789");
        das.executar();

        assertEquals(30.0, conta.getSaldo());
        assertTrue(das.isExecutada());
    }

    @Test
    void deveBloquearDasParaPessoaFisica() throws Exception {
        UsuarioPessoaFisica pf = new UsuarioPessoaFisica("U201", "Cliente PF", "senha", "CE",
                "222.222.222-22", "Professor");
        ContaPessoal conta = new ContaPessoal("0001", "20100-P", pf, 500.0);
        conta.depositar(100.0);

        PagamentoDAS das = new PagamentoDAS("TX-DAS-2", 50.0, conta, "05/2026",
                "00.000.000/0001-00", "123456789");

        assertThrows(TransacaoNaoAutorizadaException.class, das::executar);
        assertEquals(100.0, conta.getSaldo());
    }

    @Test
    void deveBloquearDasSemSaldo() throws Exception {
        UsuarioMEI mei = new UsuarioMEI("U202", "Empreendedor", "senha", "CE",
                "33.333.333/0001-33", "Servico UFC", LocalDate.now());
        ContaEmpresarial conta = new ContaEmpresarial("0001", "20200-X", mei);

        PagamentoDAS das = new PagamentoDAS("TX-DAS-3", 50.0, conta, "05/2026", mei.getCnpj(), "123456789");

        assertThrows(TransacaoNaoAutorizadaException.class, das::executar);
    }
}
