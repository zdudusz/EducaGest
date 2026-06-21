package service;

import enums.SituacaoFinal;
import model.*;

import java.util.*;

/**
 * Gera saídas de desempenho: boletim individual, ranking da turma e
 * listagens de alunos em recuperação/reprovados.
 */
public class Relatorio {

    private final Repositorio repo;
    private final GestorAvaliacoes gestorAvaliacoes;
    private final GestorFrequencias gestorFrequencias;

    public Relatorio() {
        this.repo = Repositorio.getInstancia();
        this.gestorAvaliacoes = new GestorAvaliacoes();
        this.gestorFrequencias = new GestorFrequencias();
    }

    /**
     * Boletim individual com todas as disciplinas em que o aluno tem avaliação.
     */
    public String gerarBoletim(Aluno aluno) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("            BOLETIM INDIVIDUAL - EducaGest\n");
        sb.append("====================================================\n");
        sb.append("Aluno....: ").append(aluno.getNome()).append("\n");
        sb.append("Matrícula: ").append(aluno.getMatricula()).append("\n");
        sb.append("CPF......: ").append(aluno.getCpf()).append("\n");
        sb.append("Turno....: ").append(aluno.getTurno()).append("\n");
        sb.append("Situação.: ").append(aluno.getSituacao()).append("\n");
        sb.append("----------------------------------------------------\n");
        sb.append(String.format("%-22s %7s %7s %-12s%n", "Disciplina", "Média", "Freq%", "Situação"));
        sb.append("----------------------------------------------------\n");

        Set<Disciplina> disciplinas = coletarDisciplinasDoAluno(aluno);
        if (disciplinas.isEmpty()) {
            sb.append("Nenhuma avaliação registrada para este aluno.\n");
        } else {
            for (Disciplina d : disciplinas) {
                double media = gestorAvaliacoes.calcularMedia(aluno, d);
                double freq = gestorFrequencias.calcularPercentual(aluno, d);
                SituacaoFinal sit = gestorAvaliacoes.situacaoNaDisciplina(aluno, d);
                String alerta = (freq < gestorFrequencias.getLimiteMinimo()) ? " *" : "";
                sb.append(String.format("%-22s %7.1f %6.0f%% %-12s%s%n",
                        truncar(d.getNome(), 22), media, freq, sit, alerta));
            }
            sb.append("----------------------------------------------------\n");
            sb.append("(*) Frequência abaixo de ")
              .append((int) gestorFrequencias.getLimiteMinimo()).append("%\n");
        }
        sb.append("====================================================\n");
        return sb.toString();
    }

    private Set<Disciplina> coletarDisciplinasDoAluno(Aluno aluno) {
        Set<Disciplina> disciplinas = new LinkedHashSet<>();
        for (Avaliacao av : gestorAvaliacoes.listarPorAluno(aluno)) {
            disciplinas.add(av.getDisciplina());
        }
        return disciplinas;
    }

    /**
     * Ranking dos alunos de uma turma ordenados pela média geral (decrescente).
     */
    public String gerarRelatorioTurma(Turma turma) {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("        RELATÓRIO DA TURMA: ").append(turma.getCodigo()).append("\n");
        if (turma.getDisciplina() != null) {
            sb.append("        Disciplina: ").append(turma.getDisciplina().getNome()).append("\n");
        }
        sb.append("====================================================\n");

        List<Aluno> alunos = new ArrayList<>(turma.getAlunos());
        Disciplina disc = turma.getDisciplina();

        alunos.sort((a, b) -> {
            double ma = (disc != null) ? gestorAvaliacoes.calcularMedia(a, disc) : 0;
            double mb = (disc != null) ? gestorAvaliacoes.calcularMedia(b, disc) : 0;
            return Double.compare(mb, ma);
        });

        if (alunos.isEmpty()) {
            sb.append("Nenhum aluno matriculado nesta turma.\n");
        } else {
            int pos = 1;
            sb.append(String.format("%-4s %-26s %7s%n", "Pos", "Aluno", "Média"));
            sb.append("----------------------------------------------------\n");
            for (Aluno a : alunos) {
                double media = (disc != null) ? gestorAvaliacoes.calcularMedia(a, disc) : 0;
                sb.append(String.format("%-4d %-26s %7.1f%n", pos++, truncar(a.getNome(), 26), media));
            }
        }
        sb.append("====================================================\n");
        return sb.toString();
    }

    /**
     * Lista alunos que estão em recuperação ou reprovados em qualquer disciplina.
     */
    public String listarRecuperacaoEReprovados() {
        StringBuilder sb = new StringBuilder();
        sb.append("====================================================\n");
        sb.append("     ALUNOS EM RECUPERAÇÃO OU REPROVADOS\n");
        sb.append("====================================================\n");

        boolean encontrou = false;
        for (Aluno aluno : repo.getAlunos()) {
            for (Disciplina d : coletarDisciplinasDoAluno(aluno)) {
                SituacaoFinal sit = gestorAvaliacoes.situacaoNaDisciplina(aluno, d);
                if (sit == SituacaoFinal.RECUPERACAO || sit == SituacaoFinal.REPROVADO) {
                    double media = gestorAvaliacoes.calcularMedia(aluno, d);
                    sb.append(String.format("%-22s | %-18s | %.1f | %s%n",
                            truncar(aluno.getNome(), 22), truncar(d.getNome(), 18), media, sit));
                    encontrou = true;
                }
            }
        }
        if (!encontrou) {
            sb.append("Nenhum aluno em recuperação ou reprovado.\n");
        }
        sb.append("====================================================\n");
        return sb.toString();
    }

    private String truncar(String texto, int max) {
        if (texto == null) return "";
        return texto.length() <= max ? texto : texto.substring(0, max - 1) + "…";
    }
}
