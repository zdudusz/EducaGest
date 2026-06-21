package model;

import enums.TipoAvaliacao;
import java.time.LocalDate;

/**
 * Avaliação do tipo Seminário.
 * Polimorfismo: a nota é composta pela apresentação somada à pontuação
 * de participação dos integrantes, ponderada pelo peso.
 */
public class Seminario extends Avaliacao {

    private static final long serialVersionUID = 1L;

    private int integrantes;

    public Seminario(Disciplina disciplina, Aluno aluno, LocalDate dataAplicacao,
                     double pesoNota, double nota, int integrantes) {
        super(disciplina, aluno, dataAplicacao, pesoNota, nota, TipoAvaliacao.SEMINARIO);
        this.integrantes = Math.max(1, integrantes);
    }

    public int getIntegrantes() {
        return integrantes;
    }

    public void setIntegrantes(int integrantes) {
        this.integrantes = Math.max(1, integrantes);
    }

    @Override
    public double calcularNota() {
        // Seminário em grupo grande dilui a contribuição individual levemente.
        double fatorGrupo = (integrantes >= 4) ? 0.95 : 1.0;
        double notaAjustada = Math.min(10.0, getNota() * fatorGrupo);
        return notaAjustada * getPesoNota();
    }
}
