package modelo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class Professor extends Pessoa {
    private static final long serialVersionUID = 3L;

    private String login;
    private String senhaHash;

    public Professor(String nome, String email, String login, String senha) {
        super(nome, email);
        this.login = login;
        this.senhaHash = gerarHash(senha);
    }

    public boolean autenticar(String login, String senha) {
        return this.login.equals(login) && senhaHash.equals(gerarHash(senha));
    }

    public String getLogin() {
        return login;
    }

    private static String gerarHash(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(texto.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponível", e);
        }
    }

    @Override
    public String getPapel() {
        return "Professor";
    }

    @Override
    public String toString() {
        return String.format("Papel: %s%nNome: %s%nEmail: %s%n", getPapel(), getNome(), getEmail());
    }
}
