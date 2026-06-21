package enums;

public enum SituacaoFinal {
    APROVADO("Aprovado"),
    REPROVADO("Reprovado"),
    RECUPERACAO("Recuperação"),
    EM_CURSO("Em Curso");

    private final String descricao;

    SituacaoFinal(String descricao) {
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
