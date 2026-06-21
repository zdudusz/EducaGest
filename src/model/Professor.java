package model;

import java.util.ArrayList;

/**
 * Representa um professor que leciona uma ou mais disciplinas.
 * Herda de Pessoa.
 */
public class Professor extends Pessoa {

    private static final long serialVersionUID = 1L;

    private String registro;
    private String senha;
    private ArrayList<Disciplina> disciplinas;

    public Professor(String nome, String registro, String cpf, String email,
                     String telefone, String senha) {
        super(nome, cpf, email, telefone);
        setRegistro(registro);
        setSenha(senha);
        this.disciplinas = new ArrayList<>();
    }

    /** Construtor de compatibilidade (sem senha). */
    public Professor(String nome, String registro, String cpf, String email, String telefone) {
        this(nome, registro, cpf, email, telefone, "");
    }

    @Override
    public String getTipo() {
        return "Professor";
    }

    public String getRegistro() {
        return registro;
    }

    public void setRegistro(String registro) {
        if (registro == null || registro.trim().isEmpty()) {
            throw new IllegalArgumentException("O registro do professor não pode ser vazio.");
        }
        this.registro = registro.trim();
    }

    public String getSenha() {
        return senha == null ? "" : senha;
    }

    public void setSenha(String senha) {
        this.senha = (senha == null) ? "" : senha;
    }

    /** Verifica se a senha informada confere com a cadastrada. */
    public boolean autenticar(String tentativa) {
        return getSenha().equals(tentativa == null ? "" : tentativa);
    }

    public ArrayList<Disciplina> getDisciplinas() {
        return disciplinas;
    }

    public void adicionarDisciplina(Disciplina disciplina) {
        if (disciplina != null && !disciplinas.contains(disciplina)) {
            disciplinas.add(disciplina);
        }
    }

    @Override
    public String toString() {
        return getNome() + " [Reg: " + registro + "]";
    }
}
