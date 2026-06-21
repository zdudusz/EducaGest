package service;

import enums.StatusAluno;
import enums.Turno;
import model.Aluno;
import model.Turma;

import java.util.ArrayList;
import java.util.stream.Collectors;

/**
 * Regras de negócio para gestão de alunos: cadastro, edição e buscas.
 */
public class GestorAlunos {

    private final Repositorio repo;

    public GestorAlunos() {
        this.repo = Repositorio.getInstancia();
    }

    public Aluno cadastrar(String nome, String matricula, String cpf, String email,
                           String telefone, Turno turno, StatusAluno situacao) {
        if (buscarPorMatricula(matricula) != null) {
            throw new IllegalArgumentException("Já existe um aluno com a matrícula " + matricula + ".");
        }
        String cpfDigitos = cpf == null ? "" : cpf.replaceAll("[^0-9]", "");
        if (buscarPorCpf(cpfDigitos) != null) {
            throw new IllegalArgumentException("Já existe um aluno cadastrado com este CPF.");
        }
        Aluno aluno = new Aluno(nome, matricula, cpf, email, telefone, turno, situacao);
        repo.getAlunos().add(aluno);
        repo.getGerenciador().registrarLog("Aluno cadastrado: " + nome + " (" + matricula + ")");
        return aluno;
    }

    public Aluno buscarPorCpf(String cpfDigitos) {
        if (cpfDigitos == null || cpfDigitos.isEmpty()) return null;
        for (Aluno a : repo.getAlunos()) {
            if (a.getCpf().replaceAll("[^0-9]", "").equals(cpfDigitos)) {
                return a;
            }
        }
        return null;
    }

    public void editar(Aluno aluno, String nome, String cpf, String email,
                       String telefone, Turno turno, StatusAluno situacao) {
        aluno.setNome(nome);
        aluno.setCpf(cpf);
        aluno.setEmail(email);
        aluno.setTelefone(telefone);
        aluno.setTurno(turno);
        aluno.setSituacao(situacao);
        repo.getGerenciador().registrarLog("Aluno editado: " + aluno.getMatricula());
    }

    public void remover(Aluno aluno) {
        if (aluno.getTurma() != null) {
            aluno.getTurma().removerAluno(aluno);
        }
        repo.getAlunos().remove(aluno);
        repo.getGerenciador().registrarLog("Aluno removido: " + aluno.getMatricula());
    }

    public Aluno buscarPorMatricula(String matricula) {
        if (matricula == null) return null;
        String alvo = matricula.trim();
        for (Aluno a : repo.getAlunos()) {
            if (a.getMatricula().equalsIgnoreCase(alvo)) {
                return a;
            }
        }
        return null;
    }

    /**
     * Busca por nome usando métodos de String (toUpperCase, trim, contains).
     */
    public ArrayList<Aluno> buscarPorNome(String termo) {
        ArrayList<Aluno> resultado = new ArrayList<>();
        if (termo == null) return resultado;
        String alvo = termo.trim().toUpperCase();
        for (Aluno a : repo.getAlunos()) {
            if (a.getNome().toUpperCase().contains(alvo)) {
                resultado.add(a);
            }
        }
        return resultado;
    }

    /**
     * Busca combinada por múltiplos critérios (nome E turno) - bônus.
     */
    public ArrayList<Aluno> buscarPorNomeETurno(String termoNome, Turno turno) {
        return buscarPorNome(termoNome).stream()
                .filter(a -> turno == null || a.getTurno() == turno)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public ArrayList<Aluno> listarPorTurma(Turma turma) {
        if (turma == null) return new ArrayList<>();
        return new ArrayList<>(turma.getAlunos());
    }

    public ArrayList<Aluno> listarTodos() {
        return repo.getAlunos();
    }
}
