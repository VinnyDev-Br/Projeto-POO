package modelo;

import java.io.Serializable;
import java.util.Set;

public abstract class Pessoa implements Serializable {
    private static final long serialVersionUID = 2L;

    private static final Set<String> DOMINIOS_PERMITIDOS = Set.of(
        "gmail.com",
        "hotmail.com",
        "hotmail.com.br",
        "outlook.com",
        "outlook.com.br",
        "yahoo.com",
        "yahoo.com.br",
        "icloud.com"
    );

    private String nome;
    private String email;

    public Pessoa(String nome, String email) {
        setNome(nome);
        setEmail(email);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome não pode ser vazio.");
        }
        this.nome = nome.trim();
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String e) {
        if (e == null || e.trim().isEmpty()) {
            throw new IllegalArgumentException("Preencha o campo de e-mail.");
        }

        String emailFormatado = e.trim().toLowerCase();

        if (!emailFormatado.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$")) {
            throw new IllegalArgumentException("Formato de e-mail inválido!");
        }

        String dominio = emailFormatado.split("@")[1];
        if (!DOMINIOS_PERMITIDOS.contains(dominio)) {
            throw new IllegalArgumentException("Provedor não aceito: " + dominio);
        }

        this.email = emailFormatado;
    }

    public abstract String getPapel();

    @Override
    public abstract String toString();
}
