package enums;

public enum StatusAluno {
    ATIVO("Ativo"),
    INATIVO("Inativo"),
    TRANSFERIDO("Transferido"),
    FORMADO("Formado");

    private final String descricao;

    StatusAluno(String descricao) {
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
