package model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Registro de presença por data.
 */
public class Frequencia implements Serializable {

    private static final long serialVersionUID = 1L;

    private Aluno aluno;
    private Disciplina disciplina;
    private LocalDate data;
    private boolean presente;

    public Frequencia(Aluno aluno, Disciplina disciplina, LocalDate data, boolean presente) {
        setAluno(aluno);
        setDisciplina(disciplina);
        setData(data);
        this.presente = presente;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        if (aluno == null) {
            throw new IllegalArgumentException("O aluno da frequência é obrigatório.");
        }
        this.aluno = aluno;
    }

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(Disciplina disciplina) {
        if (disciplina == null) {
            throw new IllegalArgumentException("A disciplina da frequência é obrigatória.");
        }
        this.disciplina = disciplina;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(LocalDate data) {
        this.data = (data == null) ? LocalDate.now() : data;
    }

    public boolean isPresente() {
        return presente;
    }

    public void setPresente(boolean presente) {
        this.presente = presente;
    }

    @Override
    public String toString() {
        return data + " - " + disciplina.getNome() + ": " + (presente ? "Presente" : "Ausente");
    }
}
