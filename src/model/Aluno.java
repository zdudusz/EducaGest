package model;

import enums.StatusAluno;
import enums.Turno;

/**
 * Representa um estudante matriculado.
 * Herda de Pessoa e compõe uma Turma.
 */
public class Aluno extends Pessoa {

    private static final long serialVersionUID = 1L;

    private String matricula;
    private Turma turma;          // Composição: o aluno faz parte de uma turma
    private Turno turno;
    private StatusAluno situacao;

    public Aluno(String nome, String matricula, String cpf, String email,
                 String telefone, Turno turno, StatusAluno situacao) {
        super(nome, cpf, email, telefone);
        setMatricula(matricula);
        setTurno(turno);
        setSituacao(situacao);
    }

    @Override
    public String getTipo() {
        return "Aluno";
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        if (matricula == null || matricula.trim().isEmpty()) {
            throw new IllegalArgumentException("A matrícula não pode ser vazia.");
        }
        this.matricula = matricula.trim();
    }

    public Turma getTurma() {
        return turma;
    }

    public void setTurma(Turma turma) {
        this.turma = turma;
    }

    public Turno getTurno() {
        return turno;
    }

    public void setTurno(Turno turno) {
        if (turno == null) {
            throw new IllegalArgumentException("O turno é obrigatório.");
        }
        this.turno = turno;
    }

    public StatusAluno getSituacao() {
        return situacao;
    }

    public void setSituacao(StatusAluno situacao) {
        if (situacao == null) {
            throw new IllegalArgumentException("A situação é obrigatória.");
        }
        this.situacao = situacao;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof Aluno)) return false;
        Aluno a = (Aluno) obj;
        return matricula != null && matricula.equalsIgnoreCase(a.matricula);
    }

    @Override
    public int hashCode() {
        return matricula == null ? 0 : matricula.toUpperCase().hashCode();
    }

    @Override
    public String toString() {
        return getNome() + " [Mat: " + matricula + "]";
    }
}
