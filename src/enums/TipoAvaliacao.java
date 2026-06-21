package enums;

public enum TipoAvaliacao {
    PROVA("Prova"),
    TRABALHO("Trabalho"),
    SEMINARIO("Seminário"),
    PARTICIPACAO("Participação");

    private final String descricao;

    TipoAvaliacao(String descricao) {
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
