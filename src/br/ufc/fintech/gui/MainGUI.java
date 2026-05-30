package br.ufc.fintech.gui;

import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class MainGUI extends Application {

    @Override
    public void start(Stage palcoPrincipal) {
        palcoPrincipal.setTitle("Banco Digital Fintech UFC");

        Label titulo = new Label("Bem-vindo à Fintech UFC");
        titulo.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #2c3e50;");

        Label subtitulo = new Label("Selecione o tipo de conta para iniciar:");
        subtitulo.setStyle("-fx-font-size: 14px; -fx-text-fill: #7f8c8d;");

        Button btnContaPessoal = new Button("Conta Pessoal (Pessoa Física)");
        btnContaPessoal.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 5;");
        
        Button btnContaEmpresarial = new Button("Conta Empresarial (MEI)");
        btnContaEmpresarial.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 14px; -fx-padding: 10 20; -fx-background-radius: 5;");

        // Lógica de ligação aos botões
        btnContaPessoal.setOnAction(e -> {
            JanelaCadastro janela = new JanelaCadastro();
            janela.abrir("Conta Pessoal");
        });

        btnContaEmpresarial.setOnAction(e -> {
            JanelaCadastro janela = new JanelaCadastro();
            janela.abrir("Conta Empresarial MEI");
        });

        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().addAll(titulo, subtitulo, btnContaPessoal, btnContaEmpresarial);

        Scene cena = new Scene(layout, 500, 400);
        
        palcoPrincipal.setScene(cena);
        palcoPrincipal.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}