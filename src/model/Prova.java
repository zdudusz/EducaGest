package model;

import enums.TipoAvaliacao;
import java.time.LocalDate;

/**
 * Avaliação do tipo Prova.
 * Polimorfismo: a nota da prova é considerada integralmente (rigor maior).
 */
public class Prova extends Avaliacao {

    private static final long serialVersionUID = 1L;

    public Prova(Disciplina disciplina, Aluno aluno, LocalDate dataAplicacao,
                 double pesoNota, double nota) {
        super(disciplina, aluno, dataAplicacao, pesoNota, nota, TipoAvaliacao.PROVA);
    }

    @Override
    public double calcularNota() {
        // Prova: nota cheia ponderada pelo peso, sem bônus.
        return getNota() * getPesoNota();
    }
}
