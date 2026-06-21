package service;

import enums.SituacaoFinal;
import model.*;

import java.util.ArrayList;

/**
 * Regras de negócio para avaliações: lançamento de notas, média ponderada
 * e determinação da situação final.
 */
public class GestorAvaliacoes {

    private final Repositorio repo;

    public GestorAvaliacoes() {
        this.repo = Repositorio.getInstancia();
    }

    public void lancar(Avaliacao avaliacao) {
        repo.getAvaliacoes().add(avaliacao);
        repo.getGerenciador().registrarLog("Nota lançada: " + avaliacao.getAluno().getMatricula()
                + " - " + avaliacao.getDisciplina().getCodigo() + " = " + avaliacao.getNota());
    }

    public ArrayList<Avaliacao> listarPorAluno(Aluno aluno) {
        ArrayList<Avaliacao> lista = new ArrayList<>();
        for (Avaliacao av : repo.getAvaliacoes()) {
            if (av.getAluno().equals(aluno)) {
                lista.add(av);
            }
        }
        return lista;
    }

    public ArrayList<Avaliacao> listarPorAlunoEDisciplina(Aluno aluno, Disciplina disciplina) {
        ArrayList<Avaliacao> lista = new ArrayList<>();
        for (Avaliacao av : repo.getAvaliacoes()) {
            if (av.getAluno().equals(aluno) && av.getDisciplina().equals(disciplina)) {
                lista.add(av);
            }
        }
        return lista;
    }

    /**
     * Calcula a média ponderada usando o método polimórfico calcularNota()
     * de cada avaliação dividido pela soma dos pesos.
     */
    public double calcularMedia(Aluno aluno, Disciplina disciplina) {
        ArrayList<Avaliacao> lista = listarPorAlunoEDisciplina(aluno, disciplina);
        if (lista.isEmpty()) {
            return 0.0;
        }
        double somaPonderada = 0.0;
        double somaPesos = 0.0;
        for (Avaliacao av : lista) {
            somaPonderada += av.calcularNota(); // já multiplica nota * peso (polimórfico)
            somaPesos += av.getPesoNota();
        }
        if (somaPesos == 0) return 0.0;
        return somaPonderada / somaPesos;
    }

    public SituacaoFinal determinarSituacao(double media) {
        if (media >= 7.0) {
            return SituacaoFinal.APROVADO;
        } else if (media >= 5.0) {
            return SituacaoFinal.RECUPERACAO;
        } else {
            return SituacaoFinal.REPROVADO;
        }
    }

    public SituacaoFinal situacaoNaDisciplina(Aluno aluno, Disciplina disciplina) {
        if (listarPorAlunoEDisciplina(aluno, disciplina).isEmpty()) {
            return SituacaoFinal.EM_CURSO;
        }
        return determinarSituacao(calcularMedia(aluno, disciplina));
    }
}
