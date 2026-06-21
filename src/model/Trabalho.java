package model;

import enums.TipoAvaliacao;
import java.time.LocalDate;

/**
 * Avaliação do tipo Trabalho.
 * Polimorfismo: trabalhos entregues recebem um bônus de 5% (até o teto de 10),
 * incentivando a entrega; o resultado é ponderado pelo peso.
 */
public class Trabalho extends Avaliacao {

    private static final long serialVersionUID = 1L;

    private boolean entregue;

    public Trabalho(Disciplina disciplina, Aluno aluno, LocalDate dataAplicacao,
                    double pesoNota, double nota, boolean entregue) {
        super(disciplina, aluno, dataAplicacao, pesoNota, nota, TipoAvaliacao.TRABALHO);
        this.entregue = entregue;
    }

    public boolean isEntregue() {
        return entregue;
    }

    public void setEntregue(boolean entregue) {
        this.entregue = entregue;
    }

    @Override
    public double calcularNota() {
        double notaBase = getNota();
        if (entregue) {
            notaBase = Math.min(10.0, notaBase * 1.05); // bônus de pontualidade
        }
        return notaBase * getPesoNota();
    }
}
