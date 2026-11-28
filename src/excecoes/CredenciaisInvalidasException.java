package excecoes;

public class CredenciaisInvalidasException extends Exception {
    private static final long serialVersionUID = 1L;

    public CredenciaisInvalidasException(String mensagem) {
        super(mensagem);
    }
}
