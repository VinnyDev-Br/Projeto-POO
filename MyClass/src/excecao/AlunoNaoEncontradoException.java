package excecao;

public class AlunoNaoEncontradoException extends Exception {
    private static final long serialVersionUID = 1L;

    public AlunoNaoEncontradoException(int matricula) {
        super("Nenhum aluno encontrado com a matrícula " + matricula + ".");
    }
}
