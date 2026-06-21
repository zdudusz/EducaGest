package enums;

/**
 * Perfil de acesso ao sistema, definido na tela de login.
 * PROFESSOR tem acesso total; ALUNO tem acesso somente de leitura
 * (consulta de relatórios), sem cadastros ou lançamentos.
 */
public enum Perfil {
    PROFESSOR("Professor"),
    ALUNO("Aluno");

    private final String descricao;

    Perfil(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
