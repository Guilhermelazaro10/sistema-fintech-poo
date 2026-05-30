package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.TransferenciaPix;
import br.ufc.fintech.models.UsuarioMEI;

public class TransferenciaPixTest {

	private ContaEmpresarial conta;
	private UsuarioMEI titular;

	@BeforeEach
	public void setUp() {
		titular = new UsuarioMEI("U002", "Cliente Teste", "senha123", "CE", "99.999.999/0001-99", "Loja Teste", LocalDate.now());
		conta = new ContaEmpresarial("0001", "99999-X", titular);
		conta.depositar(100.0);
	}

	@Test
	public void testPixComSucesso() throws Exception {
		TransferenciaPix pix = new TransferenciaPix("TX-1", 50.0, conta, "chave@teste.com", "Nubank");
		pix.executar();
		
		assertEquals(50.0, conta.getSaldo());
	}

	@Test
	public void testPixSemSaldoDisparaExcecao() {
		TransferenciaPix pixFalha = new TransferenciaPix("TX-2", 500.0, conta, "chave@teste.com", "Nubank");
		
		assertThrows(TransacaoNaoAutorizadaException.class, () -> {
			pixFalha.executar();
		});
		
		assertEquals(100.0, conta.getSaldo());
	}
}