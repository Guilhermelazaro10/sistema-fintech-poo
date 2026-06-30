package br.ufc.fintech.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import br.ufc.fintech.system.SistemaFintech;

public class MainGUI {

    public static void abrirTelaInicial() {
        try {
            SistemaFintech.getInstancia().carregarDadosDeArquivo();
        } catch (Exception erro) {
            GuiAlerta.aviso("Dados nao carregados",
                    "Nao foi possivel carregar o arquivo de dados: " + erro.getMessage());
        }

        JFrame janela = new JFrame("Banco Digital Fintech UFC");
        janela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        janela.setSize(560, 650);
        janela.setMinimumSize(new Dimension(520, 600));
        janela.setLocationRelativeTo(null);

        JPanel centro = new JPanel();
        centro.setLayout(new BoxLayout(centro, BoxLayout.Y_AXIS));
        centro.setBackground(Color.WHITE);
        centro.setBorder(BorderFactory.createEmptyBorder(70, 60, 70, 60));

        JLabel marca = ComponentesGui.rotulo("Fintech UFC", 15, Font.BOLD, ComponentesGui.PRIMARIA);
        JLabel titulo = ComponentesGui.rotulo("Banco Digital", 34, Font.BOLD, ComponentesGui.AZUL_ESCURO);
        JLabel subtitulo = ComponentesGui.rotulo(
                "Sua conta moderna, segura e simples para movimentar dinheiro.",
                14, Font.PLAIN, ComponentesGui.CINZA_TEXTO);

        JButton btnLogin = ComponentesGui.botao("Acessar minha conta (Login)", ComponentesGui.PRIMARIA);
        JButton btnPf = ComponentesGui.botao("Abrir conta PF", ComponentesGui.ESMERALDA);
        JButton btnMei = ComponentesGui.botao("Abrir conta MEI (Empresarial)", ComponentesGui.AZUL_ESCURO);

        btnLogin.addActionListener(evento -> new JanelaLogin(janela).setVisible(true));
        btnPf.addActionListener(evento -> new JanelaCadastro("PF", janela).setVisible(true));
        btnMei.addActionListener(evento -> new JanelaCadastro("MEI", janela).setVisible(true));

        centro.add(marca);
        centro.add(ComponentesGui.espaco(6));
        centro.add(titulo);
        centro.add(ComponentesGui.espaco(10));
        centro.add(subtitulo);
        centro.add(ComponentesGui.espaco(34));
        centro.add(btnLogin);
        centro.add(ComponentesGui.espaco(12));
        centro.add(btnPf);
        centro.add(ComponentesGui.espaco(12));
        centro.add(btnMei);

        JPanel raiz = new JPanel(new BorderLayout());
        raiz.setBackground(Color.WHITE);
        raiz.add(centro, BorderLayout.CENTER);

        janela.setContentPane(raiz);
        janela.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(MainGUI::abrirTelaInicial);
    }
}
