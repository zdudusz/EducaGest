package service;

import model.Aluno;
import model.Disciplina;
import model.Frequencia;

import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Regras de negócio para frequência: registro de presença e cálculo de percentuais.
 */
public class GestorFrequencias {

    private static final double LIMITE_MINIMO = 75.0;

    private final Repositorio repo;

    public GestorFrequencias() {
        this.repo = Repositorio.getInstancia();
    }

    public void registrar(Aluno aluno, Disciplina disciplina, LocalDate data, boolean presente) {
        Frequencia f = new Frequencia(aluno, disciplina, data, presente);
        repo.getFrequencias().add(f);
        repo.getGerenciador().registrarLog("Frequência registrada: " + aluno.getMatricula()
                + " - " + disciplina.getCodigo() + " - " + (presente ? "P" : "F"));
    }

    public ArrayList<Frequencia> listarPorAlunoEDisciplina(Aluno aluno, Disciplina disciplina) {
        ArrayList<Frequencia> lista = new ArrayList<>();
        for (Frequencia f : repo.getFrequencias()) {
            if (f.getAluno().equals(aluno) && f.getDisciplina().equals(disciplina)) {
                lista.add(f);
            }
        }
        return lista;
    }

    /**
     * Percentual de presença do aluno na disciplina (0 a 100).
     */
    public double calcularPercentual(Aluno aluno, Disciplina disciplina) {
        ArrayList<Frequencia> lista = listarPorAlunoEDisciplina(aluno, disciplina);
        if (lista.isEmpty()) {
            return 100.0; // sem registros = ainda não há faltas
        }
        long presencas = lista.stream().filter(Frequencia::isPresente).count();
        return (presencas * 100.0) / lista.size();
    }

    public boolean abaixoDoMinimo(Aluno aluno, Disciplina disciplina) {
        return calcularPercentual(aluno, disciplina) < LIMITE_MINIMO;
    }

    public double getLimiteMinimo() {
        return LIMITE_MINIMO;
    }
}
