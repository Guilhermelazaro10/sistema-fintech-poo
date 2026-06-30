package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.models.ContaBancaria;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.system.SistemaFintech;

class SistemaFintechTest {

    private SistemaFintech sistema;
    private Path arquivoTemporario;

    @BeforeEach
    void setUp() throws Exception {
        sistema = SistemaFintech.getInstancia();
        arquivoTemporario = Files.createTempFile("fintech-test-", ".csv");
        Files.deleteIfExists(arquivoTemporario);
        sistema.configurarArquivoDados(arquivoTemporario);
        sistema.limparSessao();
        sistema.carregarDadosDeArquivo();
    }

    @AfterEach
    void tearDown() throws Exception {
        sistema.limparSessao();
        Files.deleteIfExists(arquivoTemporario);
    }

    @Test
    void deveSerSingleton() {
        assertSame(sistema, SistemaFintech.getInstancia());
    }

    @Test
    void deveCriarContaPessoaFisicaEAutenticar() throws Exception {
        sistema.criarContaPessoaFisica("Cliente PF", "senha123", "CE", "123.456.789-00", "Analista");

        assertTrue(sistema.getUsuarioAtivo().isPresent());
        assertTrue(sistema.autenticar("123.456.789-00", "senha123"));
        assertFalse(sistema.autenticar("123.456.789-00", "senhaErrada"));
    }

    @Test
    void devePersistirECarregarConta() throws Exception {
        sistema.criarContaPessoaFisica("Cliente PF", "senha123", "CE", "123.456.789-00", "Analista");
        sistema.depositar(250.0);

        sistema.limparSessao();
        sistema.carregarDadosDeArquivo();

        assertEquals(1, sistema.getContasRegistradas().size());
        assertTrue(sistema.autenticar("123.456.789-00", "senha123"));

        ContaBancaria conta = sistema.getContaAtiva().orElseThrow();
        assertEquals(250.0, conta.getSaldo());
    }

    @Test
    void devePersistirHistoricoDeOperacoesEntreExecucoes() throws Exception {
        sistema.criarContaPessoaFisica("Cliente PF", "senha123", "CE", "123.456.789-00", "Analista");
        sistema.depositar(100.0);
        sistema.realizarPix("cliente@pix.com", "Banco UFC", 40.0);

        sistema.limparSessao();
        sistema.carregarDadosDeArquivo();

        assertEquals(1, sistema.getHistoricoOperacoes().size());
        assertTrue(sistema.autenticar("123.456.789-00", "senha123"));
        assertEquals(60.0, sistema.getContaAtiva().orElseThrow().getSaldo());
    }

    @Test
    void deveRegistrarPixNoHistorico() throws Exception {
        sistema.criarContaPessoaFisica("Cliente PF", "senha123", "CE", "123.456.789-00", "Analista");
        sistema.depositar(100.0);

        sistema.realizarPix("cliente@pix.com", "Banco UFC", 40.0);

        assertEquals(60.0, sistema.getContaAtiva().orElseThrow().getSaldo());
        assertEquals(1, sistema.getHistoricoOperacoes().size());
    }

    @Test
    void deveRemoverContaAtivaEPersistirRemocao() throws Exception {
        sistema.criarContaPessoaFisica("Cliente PF", "senha123", "CE", "123.456.789-00", "Analista");
        sistema.depositar(150.0);

        sistema.removerContaAtiva();

        sistema.carregarDadosDeArquivo();
        assertTrue(sistema.getContasRegistradas().isEmpty());
        assertFalse(sistema.autenticar("123.456.789-00", "senha123"));
    }

    @Test
    void deveRegistrarReceitaDoMeiEPersistir() throws Exception {
        sistema.criarContaMEI("Empreendedora", "senha123", "CE", "11.111.111/0001-11", "Loja UFC");

        sistema.registrarReceita(5000.0);

        sistema.limparSessao();
        sistema.carregarDadosDeArquivo();
        assertTrue(sistema.autenticar("11.111.111/0001-11", "senha123"));

        ContaEmpresarial conta = (ContaEmpresarial) sistema.getContaAtiva().orElseThrow();
        assertEquals(5000.0, conta.getFaturamentoAnualAcumulado());
        assertEquals(5000.0, conta.getSaldo());
    }

    @Test
    void deveBloquearReceitaParaContaPfPelaFachada() throws Exception {
        sistema.criarContaPessoaFisica("Cliente PF", "senha123", "CE", "123.456.789-00", "Analista");

        assertThrows(TransacaoNaoAutorizadaException.class, () -> sistema.registrarReceita(100.0));
    }

    @Test
    void deveBloquearDasParaContaPfPelaFachada() throws Exception {
        sistema.criarContaPessoaFisica("Cliente PF", "senha123", "CE", "123.456.789-00", "Analista");
        sistema.depositar(100.0);

        assertThrows(TransacaoNaoAutorizadaException.class,
                () -> sistema.pagarDAS("05/2026", "123456789", 50.0));
        assertEquals(100.0, sistema.getContaAtiva().orElseThrow().getSaldo());
    }
}
