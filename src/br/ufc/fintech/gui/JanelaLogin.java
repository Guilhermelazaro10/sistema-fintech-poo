package br.ufc.fintech.gui;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import br.ufc.fintech.system.SistemaFintech;

public class JanelaLogin extends JDialog {

    private final JFrame origem;
    private final SistemaFintech sistema;
    private final JTextField documento = ComponentesGui.campo();
    private final JPasswordField senha = ComponentesGui.campoSenha();

    public JanelaLogin(JFrame origem, SistemaFintech sistema) {
        super(origem, "Login - Fintech UFC", true);
        this.origem = origem;
        this.sistema = sistema;
        montarTela();
    }

    private void montarTela() {
        setSize(460, 400);
        setLocationRelativeTo(origem);

        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createEmptyBorder(34, 40, 34, 40));

        JButton entrar = ComponentesGui.botao("Entrar na minha conta", ComponentesGui.PRIMARIA);
        entrar.addActionListener(e -> autenticar());

        painel.add(ComponentesGui.titulo("Acesse sua conta"));
        painel.add(ComponentesGui.espaco(6));
        painel.add(ComponentesGui.subtitulo("Entre com CPF/CNPJ e senha cadastrados."));
        painel.add(ComponentesGui.espaco(22));
        painel.add(ComponentesGui.rotuloCampo("CPF / CNPJ"));
        painel.add(ComponentesGui.espaco(4));
        painel.add(documento);
        painel.add(ComponentesGui.espaco(14));
        painel.add(ComponentesGui.rotuloCampo("Senha"));
        painel.add(ComponentesGui.espaco(4));
        painel.add(senha);
        painel.add(ComponentesGui.espaco(26));
        painel.add(entrar);

        setContentPane(painel);
    }

    private void autenticar() {
        try {
            sistema.carregarDadosDeArquivo();

            if (sistema.getContasRegistradas().isEmpty()) {
                GuiAlerta.aviso("Nenhuma conta encontrada", "Abra uma conta antes de tentar acessar o banco.");
                return;
            }

            if (!sistema.autenticar(documento.getText().trim(), new String(senha.getPassword()))) {
                GuiAlerta.erro("Login recusado", "CPF/CNPJ ou senha invalidos.");
                return;
            }

            dispose();
            if (origem != null) {
                origem.dispose();
            }
            JanelaDashboard.abrir(sistema);
        } catch (Exception erro) {
            GuiAlerta.erro("Erro ao fazer login", erro.getMessage());
        }
    }
}
