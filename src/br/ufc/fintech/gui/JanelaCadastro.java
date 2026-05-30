package br.ufc.fintech.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class JanelaCadastro {

    public void abrir(String tipoConta) {
        Stage palcoCadastro = new Stage();
        palcoCadastro.setTitle("Registo de " + tipoConta);

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setVgap(15);
        grid.setHgap(10);
        grid.setAlignment(Pos.CENTER);

        // Campos do formulário
        TextField txtNome = new TextField();
        txtNome.setPromptText("Nome Completo");

        TextField txtDocumento = new TextField();
        txtDocumento.setPromptText(tipoConta.contains("MEI") ? "CNPJ" : "CPF");

        PasswordField txtSenha = new PasswordField();
        txtSenha.setPromptText("Senha");

        Button btnSalvar = new Button("Concluir Registo");
        btnSalvar.setStyle("-fx-background-color: #27ae60; -fx-text-fill: white; -fx-font-weight: bold;");

        // Adicionar elementos ao Grid
        grid.add(new Label("Nome:"), 0, 0);
        grid.add(txtNome, 1, 0);
        grid.add(new Label(tipoConta.contains("MEI") ? "CNPJ:" : "CPF:"), 0, 1);
        grid.add(txtDocumento, 1, 1);
        grid.add(new Label("Senha:"), 0, 2);
        grid.add(txtSenha, 1, 2);
        grid.add(btnSalvar, 1, 3);

        // Ação do botão salvar
        btnSalvar.setOnAction(e -> {
            System.out.println("Registando " + tipoConta + ": " + txtNome.getText());
            // Aqui poderás futuramente chamar a lógica da tua base de dados
            palcoCadastro.close(); 
        });

        Scene cena = new Scene(grid, 400, 300);
        palcoCadastro.setScene(cena);
        palcoCadastro.show();
    }
}