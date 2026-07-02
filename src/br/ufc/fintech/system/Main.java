package br.ufc.fintech.system;

import javax.swing.SwingUtilities;

import br.ufc.fintech.gui.MainGUI;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> MainGUI.abrirTelaInicial(new SistemaFintech()));
    }
}
