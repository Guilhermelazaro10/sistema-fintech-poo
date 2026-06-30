package br.ufc.fintech.system;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Scanner;

import br.ufc.fintech.exceptions.TransacaoNaoAutorizadaException;
import br.ufc.fintech.models.ContaBancaria;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.ContaPessoal;
import br.ufc.fintech.models.OperacaoFinanceira;
import br.ufc.fintech.models.PagamentoDAS;
import br.ufc.fintech.models.TransferenciaPix;
import br.ufc.fintech.models.Usuario;
import br.ufc.fintech.models.UsuarioMEI;
import br.ufc.fintech.models.UsuarioPessoaFisica;

public final class SistemaFintech {

    private static final Path ARQUIVO_PADRAO = Path.of("dados_banco.csv");
    private static final String SEPARADOR = ";";
    private static final SistemaFintech INSTANCIA = new SistemaFintech();

    private final List<ContaBancaria> contasRegistradas;
    private final List<OperacaoFinanceira> historicoOperacoes;
    private Path arquivoBancoDados;

    private ContaBancaria contaAtiva;
    private Usuario usuarioAtivo;

    private SistemaFintech() {
        this.contasRegistradas = new ArrayList<>();
        this.historicoOperacoes = new ArrayList<>();
        this.arquivoBancoDados = ARQUIVO_PADRAO;
    }

    public static SistemaFintech getInstancia() {
        return INSTANCIA;
    }

    public synchronized void abrirNovaConta(ContaBancaria conta) throws IOException {
        Objects.requireNonNull(conta, "Conta e obrigatoria.");
        String numero = conta.getNumeroConta();
        String documento = conta.getTitular().getDocumento();

        boolean numeroEmUso = contasRegistradas.stream().anyMatch(c -> c.getNumeroConta().equals(numero));
        if (numeroEmUso) {
            throw new IllegalArgumentException("Ja existe uma conta com este numero.");
        }
        boolean documentoEmUso = contasRegistradas.stream().anyMatch(c -> c.getTitular().getDocumento().equals(documento));
        if (documentoEmUso) {
            throw new IllegalArgumentException("Ja existe uma conta cadastrada para este documento.");
        }

        contasRegistradas.add(conta);
        salvarDadosEmArquivo();
    }

    public synchronized void criarContaPessoaFisica(String nomeCompleto, String senha, String endereco,
                                                    String cpf, String ocupacaoPrincipal) throws IOException {
        ContaUsuarioFactory.CadastroConta cadastro = ContaUsuarioFactory.criarPessoaFisica(
                nomeCompleto, senha, endereco, cpf, ocupacaoPrincipal);
        abrirNovaConta(cadastro.conta());
        definirSessao(cadastro.conta());
    }

    public synchronized void criarContaMEI(String nomeCompleto, String senha, String endereco,
                                           String cnpj, String nomeFantasia) throws IOException {
        ContaUsuarioFactory.CadastroConta cadastro = ContaUsuarioFactory.criarMEI(
                nomeCompleto, senha, endereco, cnpj, nomeFantasia);
        abrirNovaConta(cadastro.conta());
        definirSessao(cadastro.conta());
    }

    public synchronized void removerContaAtiva() throws IOException {
        if (contaAtiva == null) {
            throw new IllegalStateException("Nenhuma conta ativa para remover.");
        }
        String numero = contaAtiva.getNumeroConta();
        contasRegistradas.removeIf(conta -> conta.getNumeroConta().equals(numero));
        historicoOperacoes.removeIf(operacao -> operacao.getContaOrigem().getNumeroConta().equals(numero));
        limparSessao();
        salvarDadosEmArquivo();
    }

    public synchronized boolean autenticar(String documento, String senha) {
        if (documento == null || senha == null) {
            return false;
        }
        String doc = documento.trim();
        for (ContaBancaria conta : contasRegistradas) {
            Usuario titular = conta.getTitular();
            if (titular.getDocumento().equals(doc) && titular.autenticar(senha)) {
                definirSessao(conta);
                return true;
            }
        }
        return false;
    }

    public synchronized void depositar(double valor) throws TransacaoNaoAutorizadaException, IOException {
        exigirContaAtiva();
        contaAtiva.depositar(valor);
        salvarDadosEmArquivo();
    }

    public synchronized void registrarReceita(double valor) throws Exception {
        exigirContaAtiva();
        if (!(contaAtiva instanceof ContaEmpresarial empresarial)) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: apenas contas MEI registram receita.");
        }
        empresarial.registrarReceita(valor);
        salvarDadosEmArquivo();
    }

    public synchronized TransferenciaPix realizarPix(String chavePix, String bancoDestino, double valor) throws Exception {
        exigirContaAtiva();
        TransferenciaPix pix = new TransferenciaPix(gerarIdTransacao(), valor, contaAtiva, chavePix, bancoDestino);
        processarOperacao(pix);
        return pix;
    }

    public synchronized PagamentoDAS pagarDAS(String mesReferencia, String codigoBarras, double valor) throws Exception {
        exigirContaAtiva();
        if (!(usuarioAtivo instanceof UsuarioMEI mei)) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: apenas contas MEI podem pagar DAS.");
        }
        PagamentoDAS das = new PagamentoDAS(gerarIdTransacao(), valor, contaAtiva,
                mesReferencia, mei.getCnpj(), codigoBarras);
        processarOperacao(das);
        return das;
    }

    public synchronized void processarOperacao(OperacaoFinanceira operacao) throws Exception {
        Objects.requireNonNull(operacao, "Operacao e obrigatoria.");
        operacao.executar();
        historicoOperacoes.add(operacao);
        salvarDadosEmArquivo();
    }

    public synchronized Optional<Usuario> getUsuarioAtivo() {
        return Optional.ofNullable(usuarioAtivo);
    }

    public synchronized Optional<ContaBancaria> getContaAtiva() {
        return Optional.ofNullable(contaAtiva);
    }

    public synchronized List<ContaBancaria> getContasRegistradas() {
        return Collections.unmodifiableList(new ArrayList<>(contasRegistradas));
    }

    public synchronized List<OperacaoFinanceira> getHistoricoOperacoes() {
        return Collections.unmodifiableList(new ArrayList<>(historicoOperacoes));
    }

    public synchronized void salvarDadosEmArquivo() throws IOException {
        if (arquivoBancoDados.getParent() != null) {
            Files.createDirectories(arquivoBancoDados.getParent());
        }

        try (BufferedWriter escritor = Files.newBufferedWriter(arquivoBancoDados, StandardCharsets.UTF_8)) {
            for (ContaBancaria conta : contasRegistradas) {
                escritor.write(formatarConta(conta));
                escritor.newLine();
            }
            for (OperacaoFinanceira operacao : historicoOperacoes) {
                escritor.write(formatarOperacao(operacao));
                escritor.newLine();
            }
        }
    }

    public synchronized void carregarDadosDeArquivo() throws IOException {
        contasRegistradas.clear();
        historicoOperacoes.clear();

        if (!Files.exists(arquivoBancoDados)) {
            rebindSessao();
            return;
        }

        List<String> linhas = Files.readAllLines(arquivoBancoDados, StandardCharsets.UTF_8);
        Map<String, ContaBancaria> contasPorNumero = new LinkedHashMap<>();

        for (String linha : linhas) {
            if (linha.isBlank()) {
                continue;
            }
            ContaBancaria conta = lerConta(linha.split(SEPARADOR, -1));
            if (conta != null) {
                contasRegistradas.add(conta);
                contasPorNumero.put(conta.getNumeroConta(), conta);
            }
        }

        for (String linha : linhas) {
            if (linha.isBlank()) {
                continue;
            }
            OperacaoFinanceira operacao = lerOperacao(linha.split(SEPARADOR, -1), contasPorNumero);
            if (operacao != null) {
                historicoOperacoes.add(operacao);
            }
        }

        rebindSessao();
    }

    public synchronized void limparSessao() {
        usuarioAtivo = null;
        contaAtiva = null;
    }

    public synchronized void configurarArquivoDados(Path arquivo) {
        this.arquivoBancoDados = (arquivo == null) ? ARQUIVO_PADRAO : arquivo;
    }

    public synchronized Path getArquivoDados() {
        return arquivoBancoDados;
    }

    private String formatarConta(ContaBancaria conta) {
        Usuario titular = conta.getTitular();
        if (conta instanceof ContaPessoal pessoal && titular instanceof UsuarioPessoaFisica pf) {
            return juntar("CONTA_PESSOAL", pessoal.getNumeroAgencia(), pessoal.getNumeroConta(),
                    String.valueOf(pessoal.getSaldo()), String.valueOf(pessoal.getLimiteChequeEspecial()),
                    pf.getIdUsuario(), pf.getNomeCompleto(), pf.getSenha(), pf.getEndereco(),
                    pf.getCpf(), pf.getOcupacaoPrincipal());
        }
        if (conta instanceof ContaEmpresarial empresarial && titular instanceof UsuarioMEI mei) {
            return juntar("CONTA_EMPRESARIAL", empresarial.getNumeroAgencia(), empresarial.getNumeroConta(),
                    String.valueOf(empresarial.getSaldo()), String.valueOf(empresarial.getLimiteFaturamentoAnual()),
                    String.valueOf(empresarial.getFaturamentoAnualAcumulado()),
                    String.valueOf(empresarial.isStatusCNPJAtivo()),
                    mei.getIdUsuario(), mei.getNomeCompleto(), mei.getSenha(), mei.getEndereco(),
                    mei.getCnpj(), mei.getNomeFantasia(), mei.getDataFormalizacao().toString());
        }
        throw new IllegalStateException("Tipo de conta nao suportado: " + conta.getClass());
    }

    private ContaBancaria lerConta(String[] c) {
        return switch (c[0]) {
            case "CONTA_PESSOAL" -> {
                UsuarioPessoaFisica pf = new UsuarioPessoaFisica(c[5], c[6], c[7], c[8], c[9], c[10]);
                yield ContaPessoal.restaurar(c[1], c[2], pf, Double.parseDouble(c[4]), Double.parseDouble(c[3]));
            }
            case "CONTA_EMPRESARIAL" -> {
                UsuarioMEI mei = new UsuarioMEI(c[7], c[8], c[9], c[10], c[11], c[12], LocalDate.parse(c[13]));
                yield ContaEmpresarial.restaurar(c[1], c[2], mei, Double.parseDouble(c[4]),
                        Double.parseDouble(c[3]), Double.parseDouble(c[5]), Boolean.parseBoolean(c[6]));
            }
            default -> null;
        };
    }

    private String formatarOperacao(OperacaoFinanceira operacao) {
        if (operacao instanceof TransferenciaPix pix) {
            return juntar("PIX", pix.getIdTransacao(), String.valueOf(pix.getValor()),
                    pix.getDataHora().toString(), pix.getContaOrigem().getNumeroConta(),
                    String.valueOf(pix.isExecutada()), pix.getChavePixDestino(), pix.getBancoDestino());
        }
        if (operacao instanceof PagamentoDAS das) {
            return juntar("DAS", das.getIdTransacao(), String.valueOf(das.getValor()),
                    das.getDataHora().toString(), das.getContaOrigem().getNumeroConta(),
                    String.valueOf(das.isExecutada()), das.getMesReferencia(), das.getCnpjPagador(),
                    das.getCodigoBarras());
        }
        throw new IllegalStateException("Tipo de operacao nao suportado: " + operacao.getClass());
    }

    private OperacaoFinanceira lerOperacao(String[] c, Map<String, ContaBancaria> contasPorNumero) {
        try {
            return switch (c[0]) {
                case "PIX" -> {
                    ContaBancaria origem = contasPorNumero.get(c[4]);
                    yield origem == null ? null : new TransferenciaPix(c[1], Double.parseDouble(c[2]), origem,
                            c[6], c[7], LocalDateTime.parse(c[3]), Boolean.parseBoolean(c[5]));
                }
                case "DAS" -> {
                    ContaBancaria origem = contasPorNumero.get(c[4]);
                    yield origem == null ? null : new PagamentoDAS(c[1], Double.parseDouble(c[2]), origem,
                            c[6], c[7], c[8], LocalDateTime.parse(c[3]), Boolean.parseBoolean(c[5]));
                }
                default -> null;
            };
        } catch (Exception e) {
            return null;
        }
    }

    private String juntar(String... campos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                sb.append(SEPARADOR);
            }
            String valor = campos[i] == null ? "" : campos[i];
            sb.append(valor.replace(SEPARADOR, ",").replace("\n", " ").replace("\r", " "));
        }
        return sb.toString();
    }

    private void definirSessao(ContaBancaria conta) {
        this.contaAtiva = conta;
        this.usuarioAtivo = (conta == null) ? null : conta.getTitular();
    }

    private void rebindSessao() {
        if (contaAtiva == null) {
            usuarioAtivo = null;
            return;
        }
        String numero = contaAtiva.getNumeroConta();
        contaAtiva = contasRegistradas.stream()
                .filter(c -> c.getNumeroConta().equals(numero))
                .findFirst()
                .orElse(null);
        usuarioAtivo = (contaAtiva == null) ? null : contaAtiva.getTitular();
    }

    private void exigirContaAtiva() throws TransacaoNaoAutorizadaException {
        if (usuarioAtivo == null || contaAtiva == null) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: nenhuma conta ativa encontrada.");
        }
    }

    private String gerarIdTransacao() {
        return "TX-" + System.currentTimeMillis();
    }

    public void iniciarSistema() {
        try (Scanner teclado = new Scanner(System.in)) {
            carregarDadosDeArquivo();
            if (contasRegistradas.isEmpty()) {
                abrirContaViaConsole(teclado);
            } else if (contaAtiva == null) {
                definirSessao(contasRegistradas.get(0));
            }
            exibirDashboardConsole(teclado);
        } catch (Exception erro) {
            System.out.println("Erro no sistema: " + erro.getMessage());
        }
    }

    private void abrirContaViaConsole(Scanner teclado) throws IOException {
        System.out.println("1 - Conta Pessoal");
        System.out.println("2 - Conta Empresarial MEI");
        int tipoConta = Integer.parseInt(teclado.nextLine());

        System.out.print("Nome completo: ");
        String nome = teclado.nextLine();
        System.out.print("Senha: ");
        String senha = teclado.nextLine();
        System.out.print("Endereco: ");
        String endereco = teclado.nextLine();

        if (tipoConta == 1) {
            System.out.print("CPF: ");
            String cpf = teclado.nextLine();
            System.out.print("Ocupacao: ");
            String ocupacao = teclado.nextLine();
            criarContaPessoaFisica(nome, senha, endereco, cpf, ocupacao);
        } else {
            System.out.print("CNPJ: ");
            String cnpj = teclado.nextLine();
            System.out.print("Nome fantasia: ");
            String fantasia = teclado.nextLine();
            criarContaMEI(nome, senha, endereco, cnpj, fantasia);
        }
    }

    private void exibirDashboardConsole(Scanner teclado) throws Exception {
        boolean executando = true;
        while (executando) {
            System.out.println("\nOla, " + usuarioAtivo.getNomeCompleto() + " | Saldo: R$ " + contaAtiva.getSaldo());
            System.out.println("1. Depositar");
            System.out.println("2. Pix");
            System.out.println("3. Pagar DAS");
            System.out.println("4. Sair");
            int opcao = Integer.parseInt(teclado.nextLine());

            switch (opcao) {
                case 1 -> {
                    System.out.print("Valor: ");
                    depositar(Double.parseDouble(teclado.nextLine()));
                }
                case 2 -> {
                    System.out.print("Chave Pix: ");
                    String chave = teclado.nextLine();
                    System.out.print("Banco destino: ");
                    String banco = teclado.nextLine();
                    System.out.print("Valor: ");
                    TransferenciaPix pix = realizarPix(chave, banco, Double.parseDouble(teclado.nextLine()));
                    System.out.println(pix.gerarComprovantePagamento());
                }
                case 3 -> {
                    System.out.print("Mes referencia: ");
                    String mes = teclado.nextLine();
                    System.out.print("Codigo de barras: ");
                    String codigo = teclado.nextLine();
                    System.out.print("Valor: ");
                    PagamentoDAS das = pagarDAS(mes, codigo, Double.parseDouble(teclado.nextLine()));
                    System.out.println(das.gerarComprovantePagamento());
                }
                case 4 -> {
                    salvarDadosEmArquivo();
                    executando = false;
                }
                default -> System.out.println("Opcao invalida.");
            }
        }
    }
}
