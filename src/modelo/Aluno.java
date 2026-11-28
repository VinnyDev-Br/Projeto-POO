package modelo;

public class Aluno extends Pessoa implements Exportavel {
    private static final long serialVersionUID = 1L;

    private static int contadorMatricula = 1;

    private int matricula;
    private String email;
    private String curso;

    public Aluno(String nome) {
        this(nome, "", "");
    }

    public Aluno(String nome, String email, String curso) {
        super(nome);
        setEmail(email);
        setCurso(curso);
        this.matricula = contadorMatricula++;
    }

    public static int getContador() {
        return contadorMatricula;
    }

    public static void setContador(int valor) {
        contadorMatricula = valor;
    }

    public int getMatricula() {
        return matricula;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        String e = (email == null) ? "" : email.trim();
        if (!e.isEmpty() && (!e.contains("@") || e.startsWith("@") || e.endsWith("@"))) {
            throw new IllegalArgumentException("E-mail inválido: " + e);
        }
        this.email = e;
    }

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        this.curso = (curso == null) ? "" : curso.trim();
    }

    @Override
    public String getPapel() {
        return "Aluno";
    }

    @Override
    public String paraLinhaCSV() {
        return matricula + ";" + Exportavel.limpar(getNome()) + ";"
                + Exportavel.limpar(email) + ";" + Exportavel.limpar(curso);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Aluno)) return false;
        return matricula == ((Aluno) o).matricula;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(matricula);
    }

    @Override
    public String toString() {
        return matricula + " - " + getNome();
    }
}
