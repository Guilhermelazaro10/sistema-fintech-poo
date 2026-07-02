package br.ufc.fintech.gui;

import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import br.ufc.fintech.models.TipoConta;
import br.ufc.fintech.system.SistemaFintech;

public class JanelaCadastro extends JDialog {

    private final boolean cadastroMei;
    private final JFrame origem;
    private final SistemaFintech sistema;

    private final JTextField nome = ComponentesGui.campo();
    private final JPasswordField senha = ComponentesGui.campoSenha();
    private final JTextField endereco = ComponentesGui.campo();
    private final JTextField documento = ComponentesGui.campo();
    private final JTextField campoExtra = ComponentesGui.campo();

    public JanelaCadastro(TipoConta tipoConta, JFrame origem, SistemaFintech sistema) {
        super(origem, "Abrir Conta", true);
        this.cadastroMei = (tipoConta == TipoConta.EMPRESARIAL_MEI);
        this.origem = origem;
        this.sistema = sistema;
        montarTela();
    }

    private void montarTela() {
        setTitle(cadastroMei ? "Abrir Conta MEI" : "Abrir Conta PF");
        setSize(520, 580);
        setLocationRelativeTo(origem);

        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        painel.add(ComponentesGui.titulo(cadastroMei ? "Abra sua conta empresarial" : "Abra sua conta pessoal"));
        painel.add(ComponentesGui.espaco(6));
        painel.add(ComponentesGui.subtitulo(cadastroMei ? "Cadastro MEI - Fintech UFC" : "Cadastro PF - Fintech UFC"));
        painel.add(ComponentesGui.espaco(20));

        adicionarCampo(painel, "Nome completo", nome);
        adicionarCampo(painel, "Senha", senha);
        adicionarCampo(painel, "Endereco (Cidade/Estado)", endereco);
        adicionarCampo(painel, cadastroMei ? "CNPJ" : "CPF", documento);
        adicionarCampo(painel, cadastroMei ? "Nome fantasia" : "Profissao", campoExtra);
        painel.add(ComponentesGui.espaco(10));

        JButton salvar = ComponentesGui.botao(cadastroMei ? "Criar conta MEI" : "Criar conta PF",
                cadastroMei ? ComponentesGui.AZUL_ESCURO : ComponentesGui.ESMERALDA);
        salvar.addActionListener(e -> salvarCadastro());
        painel.add(salvar);

        setContentPane(new JScrollPane(painel));
    }

    private void adicionarCampo(JPanel painel, String rotulo, JComponent campo) {
        painel.add(ComponentesGui.rotuloCampo(rotulo));
        painel.add(ComponentesGui.espaco(4));
        painel.add(campo);
        painel.add(ComponentesGui.espaco(12));
    }

    private void salvarCadastro() {
        try {
            validarCampos();
            String senhaTexto = new String(senha.getPassword());

            if (cadastroMei) {
                sistema.criarContaMEI(nome.getText(), senhaTexto, endereco.getText(),
                        documento.getText(), campoExtra.getText());
            } else {
                sistema.criarContaPessoaFisica(nome.getText(), senhaTexto, endereco.getText(),
                        documento.getText(), campoExtra.getText());
            }

            dispose();
            if (origem != null) {
                origem.dispose();
            }
            JanelaDashboard.abrir(sistema);
        } catch (Exception erro) {
            GuiAlerta.erro("Nao foi possivel concluir o cadastro", erro.getMessage());
        }
    }

    private void validarCampos() {
        if (nome.getText().trim().isEmpty() || new String(senha.getPassword()).trim().isEmpty()
                || endereco.getText().trim().isEmpty() || documento.getText().trim().isEmpty()
                || campoExtra.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Preencha todos os campos para abrir a conta.");
        }
    }
}
