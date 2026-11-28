package modelo;

public final class Professor extends Pessoa {
    private static final long serialVersionUID = 1L;
    private final String disciplina;

    // Sobrecarga de construtores: os dois menores delegam ao completo.
    public Professor() {
        this("Professor responsável");
    }

    public Professor(String nome) {
        this(nome, "Programação Orientada a Objetos");
    }

    public Professor(String nome, String disciplina) {
        super(nome);
        if (disciplina == null || disciplina.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a disciplina.");
        }
        this.disciplina = disciplina.trim();
    }

    public String getDisciplina() {
        return disciplina;
    }

    @Override
    public String getPapel() {
        return "Professor";
    }
}
