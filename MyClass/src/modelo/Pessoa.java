package modelo;

import java.io.Serializable;

// Classe abstrata: toda pessoa tem nome, e cada subclasse informa seu papel.
public abstract class Pessoa implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;

    protected Pessoa(String nome) {
        setNome(nome);
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome.");
        }
        this.nome = nome.trim();
    }

    public abstract String getPapel();
}
