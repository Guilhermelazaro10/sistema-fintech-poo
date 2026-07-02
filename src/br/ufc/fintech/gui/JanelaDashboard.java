package br.ufc.fintech.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import br.ufc.fintech.models.ContaBancaria;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.PagamentoDAS;
import br.ufc.fintech.models.TransferenciaPix;
import br.ufc.fintech.models.Usuario;
import br.ufc.fintech.models.UsuarioMEI;
import br.ufc.fintech.system.SistemaFintech;

public class JanelaDashboard extends JFrame {

    private final SistemaFintech sistema;
    private final NumberFormat moeda = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private JLabel saldoLabel;
    private JTextArea comprovante;

    public static void abrir(SistemaFintech sistema) {
        try {
            sistema.carregarDadosDeArquivo();
        } catch (Exception erro) {
            GuiAlerta.aviso("Dados nao carregados",
                    "Nao foi possivel carregar o arquivo de dados: " + erro.getMessage());
        }

        if (sistema.getUsuarioAtivo() == null || sistema.getContaAtiva() == null) {
            GuiAlerta.aviso("Conta nao encontrada", "Abra uma conta ou faca login novamente.");
            MainGUI.abrirTelaInicial(sistema);
            return;
        }

        new JanelaDashboard(sistema).setVisible(true);
    }

    private JanelaDashboard(SistemaFintech sistema) {
        this.sistema = sistema;
        Usuario usuario = sistema.getUsuarioAtivo();
        ContaBancaria conta = sistema.getContaAtiva();

        setTitle("Dashboard - Fintech UFC");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(860, 720);
        setMinimumSize(new Dimension(820, 680));
        setLocationRelativeTo(null);

        JPanel raiz = new JPanel(new BorderLayout(0, 20));
        raiz.setBackground(ComponentesGui.FUNDO);
        raiz.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        raiz.add(montarHeader(usuario, conta), BorderLayout.NORTH);
        raiz.add(montarConteudo(usuario), BorderLayout.CENTER);

        setContentPane(raiz);
    }

    private JPanel montarHeader(Usuario usuario, ContaBancaria conta) {
        JPanel header = new JPanel();
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        header.setBackground(ComponentesGui.AZUL_ESCURO);
        header.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel saudacao = ComponentesGui.rotulo("Ola, " + usuario.getNomeCompleto(), 22, Font.BOLD, Color.WHITE);
        JLabel tipo = ComponentesGui.rotulo(usuario.getTipoConta().getDescricao(),
                14, Font.BOLD, new Color(0xC7D2FE));
        JLabel contaInfo = ComponentesGui.rotulo(
                "Agencia " + conta.getNumeroAgencia() + "   Conta " + conta.getNumeroConta(),
                13, Font.PLAIN, new Color(0xDBEAFE));
        saldoLabel = ComponentesGui.rotulo("", 30, Font.BOLD, new Color(0x86EFAC));
        atualizarSaldo();

        JLabel taxa = ComponentesGui.rotulo(
                "Taxa de manutencao mensal: " + moeda.format(conta.calcularTaxaManutencao()),
                13, Font.PLAIN, new Color(0xC7D2FE));

        header.add(saudacao);
        header.add(ComponentesGui.espaco(6));
        header.add(tipo);
        header.add(ComponentesGui.espaco(2));
        header.add(contaInfo);
        header.add(ComponentesGui.espaco(14));
        header.add(saldoLabel);
        header.add(ComponentesGui.espaco(4));
        header.add(taxa);
        return header;
    }

    private JPanel montarConteudo(Usuario usuario) {
        JPanel grade = new JPanel(new GridLayout(0, 2, 16, 16));
        grade.setOpaque(false);
        grade.add(cardAcao("Depositar", "Adicionar saldo", ComponentesGui.ESMERALDA, e -> abrirDeposito()));
        grade.add(cardAcao("Area PIX", "Transferir agora", ComponentesGui.PRIMARIA, e -> abrirPix()));
        if (usuario instanceof UsuarioMEI) {
            grade.add(cardAcao("Pagar Imposto DAS", "Tributo MEI", ComponentesGui.CELESTE, e -> abrirDas()));
            grade.add(cardAcao("Extrato Fiscal", "Situacao do MEI", new Color(0x7C3AED), e -> abrirExtratoFiscal()));
        }
        grade.add(cardAcao("Encerrar Conta", "Remover do sistema", new Color(0xDC2626), e -> encerrarConta()));
        grade.add(cardAcao("Sair da Conta", "Salvar e encerrar", ComponentesGui.AZUL_ESCURO, e -> sair()));

        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setOpaque(false);
        topo.add(ComponentesGui.rotulo("Acoes rapidas", 18, Font.BOLD, ComponentesGui.AZUL_ESCURO), BorderLayout.NORTH);
        topo.add(grade, BorderLayout.CENTER);

        comprovante = new JTextArea("Os comprovantes das operacoes aparecem aqui.");
        comprovante.setEditable(false);
        comprovante.setLineWrap(true);
        comprovante.setWrapStyleWord(true);
        comprovante.setFont(new Font("Monospaced", Font.PLAIN, 13));
        comprovante.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(comprovante);
        scroll.setBorder(BorderFactory.createLineBorder(ComponentesGui.BORDA));
        scroll.setPreferredSize(new Dimension(0, 180));

        JPanel conteudo = new JPanel(new BorderLayout(0, 16));
        conteudo.setOpaque(false);
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(scroll, BorderLayout.CENTER);
        return conteudo;
    }

    private JButton cardAcao(String titulo, String subtitulo, Color cor, ActionListener acao) {
        JButton botao = new JButton("<html><div style='text-align:left'><b>" + titulo + "</b><br>" + subtitulo + "</div></html>");
        botao.setPreferredSize(new Dimension(210, 74));
        botao.setHorizontalAlignment(SwingConstants.LEFT);
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFont(new Font("SansSerif", Font.BOLD, 14));
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setBorderPainted(false);
        botao.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        botao.addActionListener(acao);
        return botao;
    }

    private void abrirDeposito() {
        JTextField valor = new JTextField(18);
        if (confirmar("Depositar", painelCampos("Valor do deposito (ex: 150,00)", valor))) {
            try {
                double valorDeposito = lerValor(valor.getText());
                if (valorDeposito <= 0) {
                    throw new IllegalArgumentException("Digite um valor maior que zero.");
                }
                sistema.depositar(valorDeposito);
                atualizarSaldo();
                comprovante.setText("Deposito realizado com sucesso.\nValor: " + moeda.format(valorDeposito));
                GuiAlerta.info("Deposito concluido", "O valor foi creditado na sua conta.");
            } catch (Exception erro) {
                GuiAlerta.erro("Deposito recusado", erro.getMessage());
            }
        }
    }

    private void abrirPix() {
        JTextField chave = new JTextField(18);
        JTextField banco = new JTextField(18);
        JTextField valor = new JTextField(18);
        if (confirmar("Area PIX", painelCampos("Chave PIX", chave, "Banco destino", banco, "Valor (ex: 50,00)", valor))) {
            try {
                TransferenciaPix pix = sistema.realizarPix(chave.getText().trim(), banco.getText().trim(),
                        lerValor(valor.getText()));
                atualizarSaldo();
                comprovante.setText(pix.gerarComprovantePagamento()
                        + "\nChave PIX: " + pix.getChavePixDestino()
                        + "\nBanco destino: " + pix.getBancoDestino());
                GuiAlerta.info("PIX enviado", "Transferencia realizada com sucesso.");
            } catch (Exception erro) {
                GuiAlerta.erro("Transacao recusada", erro.getMessage());
            }
        }
    }

    private void abrirDas() {
        JTextField mes = new JTextField(18);
        JTextField codigo = new JTextField(18);
        JTextField valor = new JTextField(18);
        if (confirmar("Pagar Imposto DAS",
                painelCampos("Mes de referencia (ex: 05/2026)", mes, "Codigo de barras", codigo, "Valor do DAS", valor))) {
            try {
                PagamentoDAS das = sistema.pagarDAS(mes.getText().trim(), codigo.getText().trim(),
                        lerValor(valor.getText()));
                atualizarSaldo();
                comprovante.setText(das.gerarComprovantePagamento()
                        + "\nMes referencia: " + das.getMesReferencia()
                        + "\nCNPJ pagador: " + das.getCnpjPagador()
                        + "\nCodigo de barras: " + das.getCodigoBarras());
                GuiAlerta.info("DAS pago", "Pagamento do imposto MEI realizado com sucesso.");
            } catch (Exception erro) {
                GuiAlerta.erro("Pagamento recusado", erro.getMessage());
            }
        }
    }

    private JPanel painelCampos(Object... itens) {
        JPanel painel = new JPanel(new GridLayout(0, 1, 4, 6));
        for (Object item : itens) {
            if (item instanceof String) {
                painel.add(new JLabel((String) item));
            } else {
                painel.add((java.awt.Component) item);
            }
        }
        return painel;
    }

    private boolean confirmar(String titulo, JPanel formulario) {
        int resposta = JOptionPane.showConfirmDialog(this, formulario, titulo,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        return resposta == JOptionPane.OK_OPTION;
    }

    private double lerValor(String texto) {
        String normalizado = texto.trim().replace("R$", "").replace(".", "").replace(",", ".");
        if (normalizado.isEmpty()) {
            throw new IllegalArgumentException("Informe um valor valido.");
        }
        return Double.parseDouble(normalizado);
    }

    private void atualizarSaldo() {
        saldoLabel.setText("Saldo " + moeda.format(sistema.getContaAtiva().getSaldo()));
    }

    private void abrirExtratoFiscal() {
        if (sistema.getContaAtiva() instanceof ContaEmpresarial) {
            ContaEmpresarial empresarial = (ContaEmpresarial) sistema.getContaAtiva();
            new JanelaExtratoFiscal(this, sistema, empresarial, this::atualizarSaldo).setVisible(true);
        } else {
            GuiAlerta.aviso("Indisponivel", "O extrato fiscal e exclusivo de contas MEI.");
        }
    }

    private void encerrarConta() {
        int resposta = JOptionPane.showConfirmDialog(this,
                "Tem certeza? Isso remove a conta e todo o seu historico permanentemente.",
                "Encerrar conta", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (resposta != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            sistema.removerContaAtiva();
            GuiAlerta.info("Conta encerrada", "Sua conta foi removida do sistema.");
            dispose();
            MainGUI.abrirTelaInicial(sistema);
        } catch (Exception erro) {
            GuiAlerta.erro("Nao foi possivel encerrar", erro.getMessage());
        }
    }

    private void sair() {
        try {
            sistema.salvarDadosEmArquivo();
        } catch (Exception erro) {
            GuiAlerta.aviso("Dados nao salvos", "Nao foi possivel salvar antes de sair: " + erro.getMessage());
        }
        dispose();
        MainGUI.abrirTelaInicial(sistema);
    }
}
