package br.ufc.fintech.gui;

import javax.swing.JOptionPane;

// caixas de dialogo (erro, aviso, info) usando JOptionPane
final class GuiAlerta {

    private GuiAlerta() {
    }

    static void erro(String titulo, String mensagem) {
        mostrar(titulo, mensagem, JOptionPane.ERROR_MESSAGE);
    }

    static void aviso(String titulo, String mensagem) {
        mostrar(titulo, mensagem, JOptionPane.WARNING_MESSAGE);
    }

    static void info(String titulo, String mensagem) {
        mostrar(titulo, mensagem, JOptionPane.INFORMATION_MESSAGE);
    }

    private static void mostrar(String titulo, String mensagem, int tipo) {
        String texto = (mensagem == null || mensagem.isBlank()) ? "Operacao nao concluida." : mensagem;
        JOptionPane.showMessageDialog(null, texto, titulo, tipo);
    }
}
