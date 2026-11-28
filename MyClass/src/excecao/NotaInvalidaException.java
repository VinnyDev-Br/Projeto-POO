package excecao;

public class NotaInvalidaException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public NotaInvalidaException(int avaliacao) {
        super("A nota da AV" + avaliacao + " deve estar entre 0 e 10.");
    }
}
