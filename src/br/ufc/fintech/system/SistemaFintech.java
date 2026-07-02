package br.ufc.fintech.system;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import br.ufc.fintech.exceptions.LimiteFaturamentoAnualExcedidoException;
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

public class SistemaFintech {

    private static final String AGENCIA_PADRAO = "0001";
    private static final String ARQUIVO_PADRAO = "dados_banco.csv";
    private static final String SEPARADOR = ";";

    private final List<ContaBancaria> contasRegistradas = new ArrayList<>();
    private final List<OperacaoFinanceira> historicoOperacoes = new ArrayList<>();
    private String arquivoDados = ARQUIVO_PADRAO;

    private ContaBancaria contaAtiva;
    private Usuario usuarioAtivo;

    public void abrirNovaConta(ContaBancaria conta) throws IOException {
        String numero = conta.getNumeroConta();
        String documento = conta.getTitular().getDocumento();

        for (ContaBancaria contaExistente : contasRegistradas) {
            if (contaExistente.getNumeroConta().equals(numero)) {
                throw new IllegalArgumentException("Ja existe uma conta com este numero.");
            }
            if (contaExistente.getTitular().getDocumento().equals(documento)) {
                throw new IllegalArgumentException("Ja existe uma conta cadastrada para este documento.");
            }
        }

        contasRegistradas.add(conta);
        salvarDadosEmArquivo();
    }

    public void criarContaPessoaFisica(String nomeCompleto, String senha, String endereco,
                                        String cpf, String ocupacaoPrincipal) throws IOException {
        UsuarioPessoaFisica usuario = new UsuarioPessoaFisica(gerarIdUsuario(), nomeCompleto, senha, endereco,
                cpf, ocupacaoPrincipal);
        ContaPessoal conta = new ContaPessoal(AGENCIA_PADRAO, gerarNumeroConta("P"), usuario, 500.00);
        abrirNovaConta(conta);
        definirSessao(conta);
    }

    public void criarContaMEI(String nomeCompleto, String senha, String endereco,
                               String cnpj, String nomeFantasia) throws IOException {
        UsuarioMEI usuario = new UsuarioMEI(gerarIdUsuario(), nomeCompleto, senha, endereco,
                cnpj, nomeFantasia, LocalDate.now());
        ContaEmpresarial conta = new ContaEmpresarial(AGENCIA_PADRAO, gerarNumeroConta("X"), usuario);
        abrirNovaConta(conta);
        definirSessao(conta);
    }

    public void removerContaAtiva() throws IOException {
        if (contaAtiva == null) {
            throw new IllegalStateException("Nenhuma conta ativa para remover.");
        }
        String numero = contaAtiva.getNumeroConta();
        contasRegistradas.removeIf(conta -> conta.getNumeroConta().equals(numero));
        historicoOperacoes.removeIf(operacao -> operacao.getContaOrigem().getNumeroConta().equals(numero));
        limparSessao();
        salvarDadosEmArquivo();
    }

    public boolean autenticar(String documento, String senha) {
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

    public void depositar(double valor) throws TransacaoNaoAutorizadaException, IOException {
        exigirContaAtiva();
        contaAtiva.depositar(valor);
        salvarDadosEmArquivo();
    }

    public void registrarReceita(double valor)
            throws TransacaoNaoAutorizadaException, LimiteFaturamentoAnualExcedidoException, IOException {
        exigirContaAtiva();
        if (!(contaAtiva instanceof ContaEmpresarial)) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: apenas contas MEI registram receita.");
        }
        ContaEmpresarial empresarial = (ContaEmpresarial) contaAtiva;
        empresarial.registrarReceita(valor);
        salvarDadosEmArquivo();
    }

    public TransferenciaPix realizarPix(String chavePix, String bancoDestino, double valor)
            throws TransacaoNaoAutorizadaException, IOException {
        exigirContaAtiva();
        TransferenciaPix pix = new TransferenciaPix(gerarIdTransacao(), valor, contaAtiva, chavePix, bancoDestino);
        processarOperacao(pix);
        return pix;
    }

    public PagamentoDAS pagarDAS(String mesReferencia, String codigoBarras, double valor)
            throws TransacaoNaoAutorizadaException, IOException {
        exigirContaAtiva();
        if (!(usuarioAtivo instanceof UsuarioMEI)) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: apenas contas MEI podem pagar DAS.");
        }
        UsuarioMEI mei = (UsuarioMEI) usuarioAtivo;
        PagamentoDAS das = new PagamentoDAS(gerarIdTransacao(), valor, contaAtiva,
                mesReferencia, mei.getCnpj(), codigoBarras);
        processarOperacao(das);
        return das;
    }

    public void processarOperacao(OperacaoFinanceira operacao) throws TransacaoNaoAutorizadaException, IOException {
        operacao.executar();
        historicoOperacoes.add(operacao);
        salvarDadosEmArquivo();
    }

    public Usuario getUsuarioAtivo() {
        return usuarioAtivo;
    }

    public ContaBancaria getContaAtiva() {
        return contaAtiva;
    }

    public List<ContaBancaria> getContasRegistradas() {
        return new ArrayList<>(contasRegistradas);
    }

    public List<OperacaoFinanceira> getHistoricoOperacoes() {
        return new ArrayList<>(historicoOperacoes);
    }

    public void salvarDadosEmArquivo() throws IOException {
        try (BufferedWriter escritor = new BufferedWriter(new FileWriter(arquivoDados))) {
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

    public void carregarDadosDeArquivo() throws IOException {
        contasRegistradas.clear();
        historicoOperacoes.clear();

        File arquivo = new File(arquivoDados);
        if (!arquivo.exists()) {
            atualizarSessao();
            return;
        }

        List<String> linhas = new ArrayList<>();
        try (BufferedReader leitor = new BufferedReader(new FileReader(arquivo))) {
            String linha = leitor.readLine();
            while (linha != null) {
                linhas.add(linha);
                linha = leitor.readLine();
            }
        }

        for (String linha : linhas) {
            if (linha.isBlank()) {
                continue;
            }
            ContaBancaria conta = lerConta(linha.split(SEPARADOR));
            if (conta != null) {
                contasRegistradas.add(conta);
            }
        }

        for (String linha : linhas) {
            if (linha.isBlank()) {
                continue;
            }
            OperacaoFinanceira operacao = lerOperacao(linha.split(SEPARADOR));
            if (operacao != null) {
                historicoOperacoes.add(operacao);
            }
        }

        atualizarSessao();
    }

    public void limparSessao() {
        usuarioAtivo = null;
        contaAtiva = null;
    }

    public void configurarArquivoDados(String arquivo) {
        this.arquivoDados = (arquivo == null) ? ARQUIVO_PADRAO : arquivo;
    }

    private String formatarConta(ContaBancaria conta) {
        Usuario titular = conta.getTitular();
        if (conta instanceof ContaPessoal && titular instanceof UsuarioPessoaFisica) {
            ContaPessoal pessoal = (ContaPessoal) conta;
            UsuarioPessoaFisica pf = (UsuarioPessoaFisica) titular;
            return juntar("CONTA_PESSOAL", pessoal.getNumeroAgencia(), pessoal.getNumeroConta(),
                    String.valueOf(pessoal.getSaldo()), String.valueOf(pessoal.getLimiteChequeEspecial()),
                    pf.getIdUsuario(), pf.getNomeCompleto(), pf.getSenha(), pf.getEndereco(),
                    pf.getCpf(), pf.getOcupacaoPrincipal());
        }
        if (conta instanceof ContaEmpresarial && titular instanceof UsuarioMEI) {
            ContaEmpresarial empresarial = (ContaEmpresarial) conta;
            UsuarioMEI mei = (UsuarioMEI) titular;
            return juntar("CONTA_EMPRESARIAL", empresarial.getNumeroAgencia(), empresarial.getNumeroConta(),
                    String.valueOf(empresarial.getSaldo()), String.valueOf(empresarial.getLimiteFaturamentoAnual()),
                    String.valueOf(empresarial.getFaturamentoAnualAcumulado()),
                    String.valueOf(empresarial.isStatusCNPJAtivo()),
                    mei.getIdUsuario(), mei.getNomeCompleto(), mei.getSenha(), mei.getEndereco(),
                    mei.getCnpj(), mei.getNomeFantasia(), mei.getDataFormalizacao().toString());
        }
        throw new IllegalStateException("Tipo de conta nao suportado: " + conta.getClass());
    }

    private ContaBancaria lerConta(String[] campos) {
        if (campos[0].equals("CONTA_PESSOAL")) {
            UsuarioPessoaFisica pf = new UsuarioPessoaFisica(campos[5], campos[6], campos[7],
                    campos[8], campos[9], campos[10]);
            return ContaPessoal.restaurar(campos[1], campos[2], pf,
                    Double.parseDouble(campos[4]), Double.parseDouble(campos[3]));
        }
        if (campos[0].equals("CONTA_EMPRESARIAL")) {
            UsuarioMEI mei = new UsuarioMEI(campos[7], campos[8], campos[9], campos[10],
                    campos[11], campos[12], LocalDate.parse(campos[13]));
            return ContaEmpresarial.restaurar(campos[1], campos[2], mei,
                    Double.parseDouble(campos[4]), Double.parseDouble(campos[3]),
                    Double.parseDouble(campos[5]), Boolean.parseBoolean(campos[6]));
        }
        return null;
    }

    private String formatarOperacao(OperacaoFinanceira operacao) {
        if (operacao instanceof TransferenciaPix) {
            TransferenciaPix pix = (TransferenciaPix) operacao;
            return juntar("PIX", pix.getIdTransacao(), String.valueOf(pix.getValor()),
                    pix.getDataHora().toString(), pix.getContaOrigem().getNumeroConta(),
                    String.valueOf(pix.isExecutada()), pix.getChavePixDestino(), pix.getBancoDestino());
        }
        if (operacao instanceof PagamentoDAS) {
            PagamentoDAS das = (PagamentoDAS) operacao;
            return juntar("DAS", das.getIdTransacao(), String.valueOf(das.getValor()),
                    das.getDataHora().toString(), das.getContaOrigem().getNumeroConta(),
                    String.valueOf(das.isExecutada()), das.getMesReferencia(), das.getCnpjPagador(),
                    das.getCodigoBarras());
        }
        throw new IllegalStateException("Tipo de operacao nao suportado: " + operacao.getClass());
    }

    private OperacaoFinanceira lerOperacao(String[] campos) {
        try {
            if (campos[0].equals("PIX")) {
                ContaBancaria origem = buscarContaPorNumero(campos[4]);
                if (origem == null) {
                    return null;
                }
                return new TransferenciaPix(campos[1], Double.parseDouble(campos[2]), origem,
                        campos[6], campos[7], LocalDateTime.parse(campos[3]), Boolean.parseBoolean(campos[5]));
            }
            if (campos[0].equals("DAS")) {
                ContaBancaria origem = buscarContaPorNumero(campos[4]);
                if (origem == null) {
                    return null;
                }
                return new PagamentoDAS(campos[1], Double.parseDouble(campos[2]), origem,
                        campos[6], campos[7], campos[8], LocalDateTime.parse(campos[3]),
                        Boolean.parseBoolean(campos[5]));
            }
            return null;
        } catch (Exception e) {
            // linha invalida no arquivo e ignorada
            return null;
        }
    }

    private ContaBancaria buscarContaPorNumero(String numero) {
        for (ContaBancaria conta : contasRegistradas) {
            if (conta.getNumeroConta().equals(numero)) {
                return conta;
            }
        }
        return null;
    }

    // monta uma linha do CSV, trocando ";" por "," para nao quebrar o formato
    private String juntar(String... campos) {
        StringBuilder linha = new StringBuilder();
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                linha.append(SEPARADOR);
            }
            linha.append(campos[i].replace(SEPARADOR, ","));
        }
        return linha.toString();
    }

    private void definirSessao(ContaBancaria conta) {
        this.contaAtiva = conta;
        this.usuarioAtivo = (conta == null) ? null : conta.getTitular();
    }

    // religa a sessao aos objetos recem-carregados do arquivo
    private void atualizarSessao() {
        if (contaAtiva == null) {
            usuarioAtivo = null;
            return;
        }
        contaAtiva = buscarContaPorNumero(contaAtiva.getNumeroConta());
        usuarioAtivo = (contaAtiva == null) ? null : contaAtiva.getTitular();
    }

    private void exigirContaAtiva() throws TransacaoNaoAutorizadaException {
        if (usuarioAtivo == null || contaAtiva == null) {
            throw new TransacaoNaoAutorizadaException("Operacao cancelada: nenhuma conta ativa encontrada.");
        }
    }

    private String gerarIdUsuario() {
        return "U" + System.currentTimeMillis();
    }

    private String gerarNumeroConta(String sufixo) {
        long numero = Math.abs(System.nanoTime() % 100000);
        return String.format("%05d-%s", numero, sufixo);
    }

    private String gerarIdTransacao() {
        return "TX-" + System.currentTimeMillis();
    }
}
