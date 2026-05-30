package br.ufc.fintech.tests;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import br.ufc.fintech.exceptions.LimiteFaturamentoAnualExcedidoException;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.UsuarioMEI;

public class ContaEmpresarialTest {

	private ContaEmpresarial conta;
	private UsuarioMEI titular;

	@BeforeEach
	public void setUp() {
		titular = new UsuarioMEI("U001", "Guilherme Lázaro", "senha123", "CE", "12.345.678/0001-90", "Tech Soluções", LocalDate.now());
		conta = new ContaEmpresarial("0001", "12345-X", titular);
	}

	@Test
	public void testRegistrarReceitaSucesso() throws LimiteFaturamentoAnualExcedidoException {
		conta.registrarReceita(5000.0);
		
		assertEquals(5000.0, conta.getSaldo());
		assertEquals(5000.0, conta.getFaturamentoAnualAcumulado());
	}

	@Test
	public void testExcecaoLimiteFaturamento() {
		assertThrows(LimiteFaturamentoAnualExcedidoException.class, () -> {
			conta.registrarReceita(85000.0);
		});
	}
}