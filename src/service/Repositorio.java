package service;

import model.*;
import persistence.GerenciadorArquivos;

import java.util.ArrayList;

/**
 * Repositório central em memória. Mantém todas as listas de entidades e
 * coordena o carregamento/salvamento via GerenciadorArquivos.
 * Implementado como singleton para ser acessado por toda a GUI.
 */
public class Repositorio {

    private static Repositorio instancia;

    private ArrayList<Aluno> alunos;
    private ArrayList<Professor> professores;
    private ArrayList<Disciplina> disciplinas;
    private ArrayList<Turma> turmas;
    private ArrayList<Avaliacao> avaliacoes;
    private ArrayList<Frequencia> frequencias;

    private final GerenciadorArquivos gerenciador;

    private Repositorio() {
        gerenciador = new GerenciadorArquivos();
        carregarTudo();
    }

    public static Repositorio getInstancia() {
        if (instancia == null) {
            instancia = new Repositorio();
        }
        return instancia;
    }

    public final void carregarTudo() {
        alunos = gerenciador.carregar("alunos.ser");
        professores = gerenciador.carregar("professores.ser");
        disciplinas = gerenciador.carregar("disciplinas.ser");
        turmas = gerenciador.carregar("turmas.ser");
        avaliacoes = gerenciador.carregar("avaliacoes.ser");
        frequencias = gerenciador.carregar("frequencias.ser");
        garantirAdmin();
    }

    /**
     * Garante a existência de um professor administrador padrão no primeiro uso,
     * permitindo o login inicial. Credenciais: usuário "admin" / senha "admin".
     */
    private void garantirAdmin() {
        if (professores.isEmpty()) {
            Professor admin = new Professor(
                    "admin", "admin", "00000000191", "admin@educagest.local", "900000000", "admin");
            professores.add(admin);
            gerenciador.registrarLog("Professor administrador padrão criado (admin/admin).");
        }
    }

    public void salvarTudo() {
        gerenciador.salvar(alunos, "alunos.ser");
        gerenciador.salvar(professores, "professores.ser");
        gerenciador.salvar(disciplinas, "disciplinas.ser");
        gerenciador.salvar(turmas, "turmas.ser");
        gerenciador.salvar(avaliacoes, "avaliacoes.ser");
        gerenciador.salvar(frequencias, "frequencias.ser");
        gerenciador.registrarLog("Dados salvos no disco.");
    }

    public ArrayList<Aluno> getAlunos() {
        return alunos;
    }

    public ArrayList<Professor> getProfessores() {
        return professores;
    }

    public ArrayList<Disciplina> getDisciplinas() {
        return disciplinas;
    }

    public ArrayList<Turma> getTurmas() {
        return turmas;
    }

    public ArrayList<Avaliacao> getAvaliacoes() {
        return avaliacoes;
    }

    public ArrayList<Frequencia> getFrequencias() {
        return frequencias;
    }

    public GerenciadorArquivos getGerenciador() {
        return gerenciador;
    }
}
