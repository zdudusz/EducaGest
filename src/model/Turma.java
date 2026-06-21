package model;

import enums.Turno;
import java.io.Serializable;
import java.util.ArrayList;

/**
 * Grupo de alunos numa disciplina.
 * Composição: uma Turma contém um ArrayList<Aluno>.
 */
public class Turma implements Serializable {

    private static final long serialVersionUID = 1L;

    private String codigo;
    private Disciplina disciplina;
    private Turno turno;
    private ArrayList<Aluno> alunos;

    public Turma(String codigo, Disciplina disciplina, Turno turno) {
        setCodigo(codigo);
        setDisciplina(disciplina);
        setTurno(turno);
        this.alunos = new ArrayList<>();
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("O código da turma não pode ser vazio.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(Disciplina disciplina) {
        this.disciplina = disciplina;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        if (turno == null) {
            throw new IllegalArgumentException("O turno da turma é obrigatório.");
        }
        this.turno = turno;
    }

    public ArrayList<Aluno> getAlunos() {
        return alunos;
    }

    public void matricularAluno(Aluno aluno) {
        if (aluno != null && !alunos.contains(aluno)) {
            alunos.add(aluno);
            aluno.setTurma(this);
        }
    }

    public void removerAluno(Aluno aluno) {
        alunos.remove(aluno);
        if (aluno != null && aluno.getTurma() == this) {
            aluno.setTurma(null);
        }
    }

    public int getQuantidadeAlunos() {
        return alunos.size();
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Turma)) return false;
        Turma t = (Turma) obj;
        return codigo.equalsIgnoreCase(t.codigo);
    }

    @Override
    public int hashCode() {
        return codigo.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        String disc = (disciplina != null) ? disciplina.getNome() : "Sem disciplina";
        return codigo + " - " + disc + " (" + turno + ")";
    }
}
