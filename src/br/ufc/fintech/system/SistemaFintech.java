package br.ufc.fintech.system;

import java.time.LocalDate;
import java.util.Scanner;

import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.PagamentoDAS;
import br.ufc.fintech.models.TransferenciaPix;
import br.ufc.fintech.models.UsuarioMEI;

public class SistemaFintech {

	private Scanner teclado;
	private ContaEmpresarial contaAtiva;
	private UsuarioMEI usuarioAtivo;

	public SistemaFintech() {
		this.teclado = new Scanner(System.in);
	}

	public void iniciar() {
		System.out.println("=========================================");
		System.out.println("   BEM-VINDO AO BANCO DIGITAL FINTECH    ");
		System.out.println("=========================================");
		
		telaAberturaConta();
		
		telaDashboard();
	}

	private void telaAberturaConta() {
		System.out.println("\n--- ABERTURA DE CONTA CORPORATIVA (MEI) ---");
		System.out.println("Por favor, preencha os dados abaixo:");

		System.out.print("Nome Completo do Titular: ");
		String nome = teclado.nextLine();

		System.out.print("Crie uma Senha Segura: ");
		String senha = teclado.nextLine();

		System.out.print("Endereço (Cidade/Estado): ");
		String endereco = teclado.nextLine();

		System.out.print("CNPJ da Empresa: ");
		String cnpj = teclado.nextLine();

		System.out.print("Nome Fantasia: ");
		String nomeFantasia = teclado.nextLine();

		System.out.println("\nProcessando dados no servidor...");
		
		String idGerado = "U" + System.currentTimeMillis();

		this.usuarioAtivo = new UsuarioMEI(idGerado, nome, senha, endereco, cnpj, nomeFantasia, LocalDate.now());
		this.contaAtiva = new ContaEmpresarial("0001", "77889-X", this.usuarioAtivo);

		System.out.println("✅ SUCESSO! Conta aberta e aprovada para: " + this.usuarioAtivo.getNomeFantasia());
		System.out.println("Guarde seus dados -> Agência: " + this.contaAtiva.getNumeroAgencia() + " | Conta: " + this.contaAtiva.getNumeroConta());
	}

	private void telaDashboard() {
		boolean sistemaAberto = true;

		while (sistemaAberto) {
			System.out.println("\n=========================================");
			System.out.println("Olá, " + usuarioAtivo.getNomeCompleto() + " | Saldo Atual: R$ " + contaAtiva.getSaldo());
			System.out.println("1. Depositar Fundos");
			System.out.println("2. Transferência PIX");
			System.out.println("3. Pagar Imposto MEI (DAS)");
			System.out.println("4. Sair");
			System.out.println("=========================================");
			System.out.print("Escolha uma opção: ");

			int opcao = teclado.nextInt();
			teclado.nextLine();

			try {
				switch (opcao) {
				case 1:
					System.out.print("-> Digite o valor a depositar: R$ ");
					double valorDeposito = teclado.nextDouble();
					contaAtiva.depositar(valorDeposito);
					System.out.println("✅ Depósito efetuado com sucesso!");
					break;
					
				case 2:
					System.out.println("--- ÁREA PIX ---");
					System.out.print("Chave PIX do Destinatário: ");
					String chave = teclado.nextLine();
					System.out.print("Banco de Destino: ");
					String banco = teclado.nextLine();
					System.out.print("Valor do PIX: R$ ");
					double valorPix = teclado.nextDouble();
					
					TransferenciaPix pix = new TransferenciaPix("TX-" + System.currentTimeMillis(), valorPix, contaAtiva, chave, banco);
					pix.executar();
					System.out.println("\n" + pix.gerarComprovantePagamento());
					break;
					
				case 3:
					System.out.println("--- PAGAMENTO DE TRIBUTOS ---");
					System.out.print("Mês de Referência (ex: 05/2026): ");
					String mes = teclado.nextLine();
					System.out.print("Código de Barras: ");
					String codBarras = teclado.nextLine();
					System.out.print("Valor do DAS: R$ ");
					double valorDas = teclado.nextDouble();
					
					PagamentoDAS imposto = new PagamentoDAS("TX-" + System.currentTimeMillis(), valorDas, contaAtiva, mes, usuarioAtivo.getCnpj(), codBarras);
					imposto.executar();
					System.out.println("\n" + imposto.gerarComprovantePagamento());
					break;
					
				case 4:
					System.out.println("Encerrando sua sessão de forma segura...");
					System.out.println("Obrigado por usar a Fintech UFC!");
					sistemaAberto = false;
					break;
					
				default:
					System.out.println("Opção inválida. Tente novamente.");
				}
				
			} catch (Exception erro) {
				System.out.println("\n⚠️ TRANSAÇÃO NEGADA: " + erro.getMessage());
			}
		}
		
		teclado.close();
	}
}