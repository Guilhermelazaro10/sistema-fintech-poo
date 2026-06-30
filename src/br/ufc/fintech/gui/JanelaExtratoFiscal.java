package br.ufc.fintech.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;

import br.ufc.fintech.interfaces.Tributavel;
import br.ufc.fintech.models.ContaEmpresarial;
import br.ufc.fintech.models.UsuarioMEI;
import br.ufc.fintech.system.SistemaFintech;

public class JanelaExtratoFiscal extends JDialog {

    private final ContaEmpresarial conta;
    private final Runnable aoAtualizar;
    private final JTextArea area = new JTextArea();

    public JanelaExtratoFiscal(JFrame origem, ContaEmpresarial conta, Runnable aoAtualizar) {
        super(origem, "Extrato Fiscal - MEI", true);
        this.conta = conta;
        this.aoAtualizar = aoAtualizar;
        montarTela(origem);
    }

    private void montarTela(JFrame origem) {
        setSize(520, 500);
        setLocationRelativeTo(origem);

        JPanel painel = new JPanel(new BorderLayout(0, 16));
        painel.setBackground(Color.WHITE);
        painel.setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));

        JPanel topo = new JPanel();
        topo.setLayout(new BoxLayout(topo, BoxLayout.Y_AXIS));
        topo.setOpaque(false);
        topo.add(ComponentesGui.titulo("Situacao Fiscal"));
        topo.add(ComponentesGui.espaco(4));
        topo.add(ComponentesGui.subtitulo("Dados tributarios da sua conta MEI."));

        area.setEditable(false);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ComponentesGui.BORDA),
                BorderFactory.createEmptyBorder(12, 12, 12, 12)));

        JButton registrar = ComponentesGui.botao("Registrar Receita", ComponentesGui.ESMERALDA);
        registrar.addActionListener(evento -> registrarReceita());

        JButton alternarCnpj = ComponentesGui.botao("Ativar / Inativar CNPJ", ComponentesGui.PRIMARIA);
        alternarCnpj.addActionListener(evento -> alternarStatusCnpj());

        JButton fechar = ComponentesGui.botao("Fechar", ComponentesGui.AZUL_ESCURO);
        fechar.addActionListener(evento -> dispose());

        JPanel botoes = new JPanel();
        botoes.setLayout(new BoxLayout(botoes, BoxLayout.Y_AXIS));
        botoes.setOpaque(false);
        botoes.add(registrar);
        botoes.add(ComponentesGui.espaco(10));
        botoes.add(alternarCnpj);
        botoes.add(ComponentesGui.espaco(10));
        botoes.add(fechar);

        painel.add(topo, BorderLayout.NORTH);
        painel.add(area, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);

        setContentPane(painel);
        atualizarTexto();
    }

    private void registrarReceita() {
        String entrada = JOptionPane.showInputDialog(this, "Valor da receita (ex: 1500,00):",
                "Registrar Receita", JOptionPane.PLAIN_MESSAGE);
        if (entrada == null || entrada.isBlank()) {
            return;
        }
        try {
            SistemaFintech.getInstancia().registrarReceita(lerValor(entrada));
            atualizarTexto();
            if (aoAtualizar != null) {
                aoAtualizar.run();
            }
            GuiAlerta.info("Receita registrada", "Faturamento e saldo atualizados.");
        } catch (Exception erro) {
            GuiAlerta.erro("Receita recusada", erro.getMessage());
        }
    }

    private void alternarStatusCnpj() {
        conta.alterarStatusCNPJ(!conta.isStatusCNPJAtivo());
        try {
            SistemaFintech.getInstancia().salvarDadosEmArquivo();
        } catch (Exception erro) {
            GuiAlerta.aviso("Dados nao salvos", "Nao foi possivel salvar a alteracao: " + erro.getMessage());
        }
        atualizarTexto();
    }

    private void atualizarTexto() {
        Tributavel tributavel = conta;
        StringBuilder texto = new StringBuilder(tributavel.gerarExtratoFiscal());
        texto.append("\n\nSaldo atual: R$ ").append(conta.getSaldo());
        texto.append("\nTaxa de manutencao mensal: R$ ").append(conta.calcularTaxaManutencao());
        if (conta.getTitular() instanceof UsuarioMEI mei) {
            texto.append("\nTempo de formalizacao: ").append(mei.getTempoFormalizacao()).append(" ano(s)");
        }
        area.setText(texto.toString());
    }

    private double lerValor(String texto) {
        String normalizado = texto.trim().replace("R$", "").replace(".", "").replace(",", ".");
        return Double.parseDouble(normalizado);
    }
}
