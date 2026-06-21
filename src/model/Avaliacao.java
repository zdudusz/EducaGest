package model;

import enums.TipoAvaliacao;
import java.io.Serializable;
import java.time.LocalDate;

/**
 * Superclasse abstrata para registros de avaliação aplicada.
 * Polimorfismo: calcularNota() se comporta de forma diferente em cada subclasse.
 */
public abstract class Avaliacao implements Serializable {

    private static final long serialVersionUID = 1L;

    private Disciplina disciplina;
    private Aluno aluno;
    private LocalDate dataAplicacao;
    private double pesoNota;
    private double nota;
    private TipoAvaliacao tipo;

    public Avaliacao(Disciplina disciplina, Aluno aluno, LocalDate dataAplicacao,
                     double pesoNota, double nota, TipoAvaliacao tipo) {
        setDisciplina(disciplina);
        setAluno(aluno);
        setDataAplicacao(dataAplicacao);
        setPesoNota(pesoNota);
        setNota(nota);
        this.tipo = tipo;
    }

    /**
     * Método polimórfico: cada tipo de avaliação aplica sua própria
     * lógica de cálculo da nota final ponderada.
     */
    public abstract double calcularNota();

    // ---- Getters e Setters validados ----

    public Disciplina getDisciplina() {
        return disciplina;
    }

    public void setDisciplina(Disciplina disciplina) {
        if (disciplina == null) {
            throw new IllegalArgumentException("A disciplina da avaliação é obrigatória.");
        }
        this.disciplina = disciplina;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public void setAluno(Aluno aluno) {
        if (aluno == null) {
            throw new IllegalArgumentException("O aluno da avaliação é obrigatório.");
        }
        this.aluno = aluno;
    }

    public LocalDate getDataAplicacao() {
        return dataAplicacao;
    }

    public void setDataAplicacao(LocalDate dataAplicacao) {
        this.dataAplicacao = (dataAplicacao == null) ? LocalDate.now() : dataAplicacao;
    }

    public double getPesoNota() {
        return pesoNota;
    }

    public void setPesoNota(double pesoNota) {
        if (pesoNota <= 0) {
            throw new IllegalArgumentException("O peso da nota deve ser positivo.");
        }
        this.pesoNota = pesoNota;
    }

    public double getNota() {
        return nota;
    }

    public void setNota(double nota) {
        if (nota < 0 || nota > 10) {
            throw new IllegalArgumentException("A nota deve estar entre 0 e 10.");
        }
        this.nota = nota;
    }

    public TipoAvaliacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoAvaliacao tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return tipo + " - " + disciplina.getNome() + ": " + String.format("%.1f", nota)
                + " (peso " + pesoNota + ")";
    }
}
