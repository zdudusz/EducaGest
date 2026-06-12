package com.educagest.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.net.URL;
import java.util.List;

public class MainController {

    @FXML private StackPane contentArea;
    @FXML private Label lblTituloTela;

    @FXML private Button btnDashboard;
    @FXML private Button btnAlunos;
    @FXML private Button btnProfessores;
    @FXML private Button btnDisciplinas;
    @FXML private Button btnTurmas;
    @FXML private Button btnAvaliacoes;
    @FXML private Button btnFrequencia;
    @FXML private Button btnRelatorios;
    @FXML private Button btnPersistencia;

    private List<Button> botoesMenu;

    @FXML
    public void initialize() {
        botoesMenu = List.of(
                btnDashboard, btnAlunos, btnProfessores, btnDisciplinas,
                btnTurmas, btnAvaliacoes, btnFrequencia, btnRelatorios, btnPersistencia
        );
        abrirDashboard();
    }

    @FXML private void abrirDashboard()    { navegar("/fxml/DashboardView.fxml",    btnDashboard,    "Dashboard"); }
    @FXML private void abrirAlunos()       { navegar("/fxml/AlunoView.fxml",        btnAlunos,       "Alunos"); }
    @FXML private void abrirProfessores()  { navegar("/fxml/ProfessorView.fxml",    btnProfessores,  "Professores"); }
    @FXML private void abrirDisciplinas()  { navegar("/fxml/DisciplinaView.fxml",   btnDisciplinas,  "Disciplinas"); }
    @FXML private void abrirTurmas()       { navegar("/fxml/TurmaView.fxml",        btnTurmas,       "Turmas"); }
    @FXML private void abrirAvaliacoes()   { navegar("/fxml/AvaliacaoView.fxml",    btnAvaliacoes,   "Avaliações"); }
    @FXML private void abrirFrequencia()   { navegar("/fxml/FrequenciaView.fxml",   btnFrequencia,   "Frequência"); }
    @FXML private void abrirRelatorios()   { navegar("/fxml/RelatorioView.fxml",    btnRelatorios,   "Relatórios"); }
    @FXML private void abrirPersistencia() { navegar("/fxml/PersistenciaView.fxml", btnPersistencia, "Persistência"); }

    @FXML
    private void sair() {
        Platform.exit();
    }

    private void navegar(String caminhoFxml, Button origem, String titulo) {
        destacarBotao(origem);
        if (lblTituloTela != null) {
            lblTituloTela.setText("EducaGest  •  " + titulo);
        }

        URL recurso = getClass().getResource(caminhoFxml);
        if (recurso == null) {
            mostrarPlaceholder(titulo);
            return;
        }
        try {
            Node view = FXMLLoader.load(recurso);
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            e.printStackTrace();
            mostrarPlaceholder(titulo);
        }
    }

    private void destacarBotao(Button ativo) {
        for (Button b : botoesMenu) {
            b.getStyleClass().remove("nav-button-active");
        }
        if (ativo != null && !ativo.getStyleClass().contains("nav-button-active")) {
            ativo.getStyleClass().add("nav-button-active");
        }
    }

    private void mostrarPlaceholder(String titulo) {
        Label aviso = new Label("Tela \"" + titulo + "\" em construção.");
        aviso.getStyleClass().add("page-title");
        VBox box = new VBox(aviso);
        box.setStyle("-fx-alignment: center;");
        contentArea.getChildren().setAll(box);
    }
}
