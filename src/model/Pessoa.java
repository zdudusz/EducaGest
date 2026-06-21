package model;

import java.io.Serializable;

/**
 * Superclasse abstrata que representa uma pessoa no sistema.
 * Encapsula atributos comuns a Aluno e Professor.
 */
public abstract class Pessoa implements Serializable {

    private static final long serialVersionUID = 1L;

    private String nome;
    private String cpf;
    private String email;
    private String telefone;

    public Pessoa(String nome, String cpf, String email, String telefone) {
        setNome(nome);
        setCpf(cpf);
        setEmail(email);
        setTelefone(telefone);
    }

    // Método abstrato - cada subclasse descreve seu papel
    public abstract String getTipo();

    // ---- Getters e Setters validados (Encapsulamento) ----

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        if (cpf == null) {
            throw new IllegalArgumentException("CPF não pode ser nulo.");
        }
        String somenteDigitos = cpf.replaceAll("[^0-9]", "");
        if (somenteDigitos.length() != 11) {
            throw new IllegalArgumentException("CPF inválido. Deve conter 11 dígitos.");
        }
        if (!validarCpf(somenteDigitos)) {
            throw new IllegalArgumentException("CPF inválido. Dígitos verificadores incorretos.");
        }
        // Formata como 000.000.000-00
        this.cpf = somenteDigitos.substring(0, 3) + "." +
                   somenteDigitos.substring(3, 6) + "." +
                   somenteDigitos.substring(6, 9) + "-" +
                   somenteDigitos.substring(9, 11);
    }

    private boolean validarCpf(String digits) {
        if (digits.chars().distinct().count() == 1) return false;
        int soma = 0;
        for (int i = 0; i < 9; i++) soma += (digits.charAt(i) - '0') * (10 - i);
        int r1 = soma % 11;
        int d1 = (r1 < 2) ? 0 : 11 - r1;
        if (d1 != (digits.charAt(9) - '0')) return false;
        soma = 0;
        for (int i = 0; i < 10; i++) soma += (digits.charAt(i) - '0') * (11 - i);
        int r2 = soma % 11;
        int d2 = (r2 < 2) ? 0 : 11 - r2;
        return d2 == (digits.charAt(10) - '0');
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            this.email = "";
            return;
        }
        String e = email.trim();
        if (!e.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("E-mail em formato inválido. Use o padrão usuario@dominio.com");
        }
        this.email = e;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        if (telefone == null) {
            throw new IllegalArgumentException("O telefone deve conter 9 dígitos e começar com 9.");
        }
        String somenteDigitos = telefone.replaceAll("[^0-9]", "");
        if (somenteDigitos.length() != 9 || !somenteDigitos.startsWith("9")) {
            throw new IllegalArgumentException("O telefone deve conter 9 dígitos e começar com 9.");
        }
        this.telefone = somenteDigitos;
    }

    @Override
    public String toString() {
        return nome + " (" + cpf + ")";
    }
}
