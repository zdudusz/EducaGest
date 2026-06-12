package controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Controller da tela inicial (Dashboard).
 *
 * Apenas exibe indicadores resumidos do sistema. Os valores aqui usados
 * são de demonstração; a integração com a camada de serviço/backend
 * (já existente no projeto) deve ser feita em {@link #initialize()} ou
 * via {@link #atualizarIndicadores}.
 */
public class DashboardController {

    @FXML private Label lblTotalAlunos;
    @FXML private Label lblTotalProfessores;
    @FXML private Label lblTotalDisciplinas;
    @FXML private Label lblTotalTurmas;
    @FXML private Label lblMediaGeral;
    @FXML private Label lblFrequenciaMedia;
    @FXML private Label lblAlunosRecuperacao;
    @FXML private Label lblUltimaAtualizacao;

    @FXML
    public void initialize() {
        // TODO: substituir pelos serviços reais do backend. Exemplo:
        // lblTotalAlunos.setText(String.valueOf(alunoService.contarTodos()));
        carregarIndicadoresDemo();
        atualizarHorario();
    }

    private void carregarIndicadoresDemo() {
        lblTotalAlunos.setText("128");
        lblTotalProfessores.setText("24");
        lblTotalDisciplinas.setText("16");
        lblTotalTurmas.setText("9");
        lblMediaGeral.setText("7,4");
        lblFrequenciaMedia.setText("92%");
        lblAlunosRecuperacao.setText("11 alunos em recuperação");
    }

    private void atualizarHorario() {
        String agora = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        lblUltimaAtualizacao.setText("Última atualização: " + agora);
    }

    /** Ponto de integração com o backend para atualizar os números reais. */
    public void atualizarIndicadores(int alunos, int professores,
                                     int disciplinas, int turmas) {
        lblTotalAlunos.setText(String.valueOf(alunos));
        lblTotalProfessores.setText(String.valueOf(professores));
        lblTotalDisciplinas.setText(String.valueOf(disciplinas));
        lblTotalTurmas.setText(String.valueOf(turmas));
        atualizarHorario();
    }
}
