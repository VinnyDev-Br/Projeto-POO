package excecoes;

public class AlunoDuplicadoException extends Exception {
    private static final long serialVersionUID = 1L;

    public AlunoDuplicadoException(String mensagem) {
        super(mensagem);
    }
}
