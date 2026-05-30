package br.ufc.fintech.system;

import java.io.*;
import java.time.LocalDate;
import java.util.Scanner;

import br.ufc.fintech.models.ContaBancaria;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.ContaPessoal;
import br.ufc.fintech.models.PagamentoDAS;
import br.ufc.fintech.models.TransferenciaPix;
import br.ufc.fintech.models.Usuario;
import br.ufc.fintech.models.UsuarioMEI;
import br.ufc.fintech.models.UsuarioPessoaFisica;

public class SistemaFintech {

	private Scanner teclado;
	private ContaBancaria contaAtiva;
	private Usuario usuarioAtivo;
	
	private final String ARQUIVO_DADOS = "dados_fintech.dat";

	public SistemaFintech() {
		this.teclado = new Scanner(System.in);
	}

	public void iniciar() {
		System.out.println("=========================================");
		System.out.println("   BEM-VINDO AO BANCO DIGITAL FINTECH    ");
		System.out.println("=========================================");
		
		carregarDados();
		
		if (this.usuarioAtivo == null || this.contaAtiva == null) {
			telaAberturaConta();
			salvarDados(); 
		}
		
		telaDashboard();
	}
	
	private void salvarDados() {
		try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(ARQUIVO_DADOS))) {
			oos.writeObject(this.usuarioAtivo);
			oos.writeObject(this.contaAtiva);
			System.out.println("💾 [Sistema] Dados salvos no arquivo com sucesso!");
		} catch (Exception e) {
			System.out.println("⚠️ Erro ao salvar os dados: " + e.getMessage());
		}
	}

	private void carregarDados() {
		File arquivo = new File(ARQUIVO_DADOS);
		if (arquivo.exists()) {
			try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(ARQUIVO_DADOS))) {
				this.usuarioAtivo = (Usuario) ois.readObject();
				this.contaAtiva = (ContaBancaria) ois.readObject();
				System.out.println("📂 [Sistema] Dados carregados! Bem-vindo de volta, " + this.usuarioAtivo.getNomeCompleto() + ".");
			} catch (Exception e) {
				System.out.println("⚠️ Erro ao carregar os dados: " + e.getMessage());
			}
		} else {
			System.out.println("📂 [Sistema] Nenhum registro encontrado. Por favor, crie uma nova conta.");
		}
	}

	private void telaAberturaConta() {
		System.out.println("\n--- ABERTURA DE CONTA ---");
		System.out.println("1 - Conta Pessoal (Pessoa Física)");
		System.out.println("2 - Conta Empresarial (MEI)");
		System.out.print("Escolha o tipo de conta: ");
		int tipoConta = teclado.nextInt();
		teclado.nextLine();

		System.out.println("\nPor favor, preencha os dados abaixo:");
		System.out.print("Nome Completo: ");
		String nome = teclado.nextLine();
		System.out.print("Crie uma Senha Segura: ");
		String senha = teclado.nextLine();
		System.out.print("Endereço (Cidade/Estado): ");
		String endereco = teclado.nextLine();

		System.out.println("\nProcessando dados no servidor...");
		String idGerado = "U" + System.currentTimeMillis();

		if (tipoConta == 1) {
			System.out.print("CPF: ");
			String cpf = teclado.nextLine();
			System.out.print("Profissão: ");
			String profissao = teclado.nextLine();
			
			this.usuarioAtivo = new UsuarioPessoaFisica(idGerado, nome, senha, endereco, cpf, profissao);
			this.contaAtiva = new ContaPessoal("0001", "11223-P", this.usuarioAtivo, 500.00);
			
		} else {
			System.out.print("CNPJ da Empresa: ");
			String cnpj = teclado.nextLine();
			System.out.print("Nome Fantasia: ");
			String nomeFantasia = teclado.nextLine();
			
			this.usuarioAtivo = new UsuarioMEI(idGerado, nome, senha, endereco, cnpj, nomeFantasia, LocalDate.now());
			this.contaAtiva = new ContaEmpresarial("0001", "77889-X", this.usuarioAtivo);
		}

		System.out.println("✅ SUCESSO! Conta aberta e aprovada para: " + this.usuarioAtivo.getNomeCompleto());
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
					salvarDados(); 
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
					salvarDados(); 
					break;
					
				case 3:
					if (usuarioAtivo instanceof UsuarioMEI) {
						UsuarioMEI mei = (UsuarioMEI) usuarioAtivo;
						
						System.out.println("--- PAGAMENTO DE TRIBUTOS ---");
						System.out.print("Mês de Referência (ex: 05/2026): ");
						String mes = teclado.nextLine();
						System.out.print("Código de Barras: ");
						String codBarras = teclado.nextLine();
						System.out.print("Valor do DAS: R$ ");
						double valorDas = teclado.nextDouble();
						
						PagamentoDAS imposto = new PagamentoDAS("TX-" + System.currentTimeMillis(), valorDas, contaAtiva, mes, mei.getCnpj(), codBarras);
						imposto.executar();
						System.out.println("\n" + imposto.gerarComprovantePagamento());
						salvarDados(); 
					} else {
						System.out.println("⚠️ OPERAÇÃO INVÁLIDA: Apenas contas Empresariais (MEI) podem pagar DAS.");
					}
					break;
					
				case 4:
					System.out.println("Encerrando sua sessão de forma segura...");
					System.out.println("Obrigado por usar a Fintech UFC!");
					salvarDados();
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