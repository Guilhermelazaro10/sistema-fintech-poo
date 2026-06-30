package br.ufc.fintech.gui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

// componentes Swing com estilo padronizado, reaproveitados pelas telas
final class ComponentesGui {

    static final Color PRIMARIA = new Color(0x4F46E5);
    static final Color ESMERALDA = new Color(0x10B981);
    static final Color AZUL_ESCURO = new Color(0x0F172A);
    static final Color CELESTE = new Color(0x0EA5E9);
    static final Color FUNDO = new Color(0xF1F5F9);
    static final Color CINZA_TEXTO = new Color(0x64748B);
    static final Color CINZA_ROTULO = new Color(0x334155);
    static final Color BORDA = new Color(0xE2E8F0);

    private ComponentesGui() {
    }

    static JLabel titulo(String texto) {
        return rotulo(texto, 24, Font.BOLD, AZUL_ESCURO);
    }

    static JLabel subtitulo(String texto) {
        return rotulo(texto, 13, Font.PLAIN, CINZA_TEXTO);
    }

    static JLabel rotuloCampo(String texto) {
        return rotulo(texto, 13, Font.BOLD, CINZA_ROTULO);
    }

    static JLabel rotulo(String texto, int tamanho, int estilo, Color cor) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("SansSerif", estilo, tamanho));
        label.setForeground(cor);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    static JTextField campo() {
        JTextField campo = new JTextField();
        estilizarCampo(campo);
        return campo;
    }

    static JPasswordField campoSenha() {
        JPasswordField campo = new JPasswordField();
        estilizarCampo(campo);
        return campo;
    }

    static JButton botao(String texto, Color cor) {
        JButton botao = new JButton(texto);
        botao.setAlignmentX(Component.LEFT_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        botao.setBackground(cor);
        botao.setForeground(Color.WHITE);
        botao.setFont(new Font("SansSerif", Font.BOLD, 14));
        botao.setFocusPainted(false);
        botao.setOpaque(true);
        botao.setBorderPainted(false);
        botao.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return botao;
    }

    static Component espaco(int altura) {
        return Box.createVerticalStrut(altura);
    }

    private static void estilizarCampo(JComponent campo) {
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        campo.setFont(new Font("SansSerif", Font.PLAIN, 14));
        campo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDA),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)));
    }
}
