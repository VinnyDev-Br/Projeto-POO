package modelo;

public enum Situacao {
    EM_ANDAMENTO("Em andamento"),
    APROVADO("Aprovado"),
    EM_RECUPERACAO("Em recuperação"),
    REPROVADO("Reprovado");

    private final String descricao;

    Situacao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
