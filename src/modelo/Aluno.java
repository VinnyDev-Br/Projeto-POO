package modelo;

import java.time.Year;

public class Aluno extends Pessoa implements Exportavel {
    private static final long serialVersionUID = 2L;

    private static int contadorMatricula = 1;

    private String curso;
    private int matricula;

    public Aluno(String nome, String email) {
        this(nome, email, null);
    }

    public Aluno(String nome, String email, String curso) {
        super(nome, email);
        setCurso(curso);
        gerarMatricula();
    }

    private void gerarMatricula() {
        int ano = Year.now().getValue();
        this.matricula = Integer.parseInt("" + ano + contadorMatricula);
        contadorMatricula++;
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

    public String getCurso() {
        return curso;
    }

    public void setCurso(String curso) {
        if (curso == null || curso.trim().isEmpty()) {
            this.curso = "None";
        } else {
            this.curso = curso.trim();
        }
    }

    @Override
    public String getPapel() {
        return "Aluno";
    }

    @Override
    public String paraLinhaCSV() {
        return matricula + ";" + Exportavel.limpar(getNome()) + ";"
                + Exportavel.limpar(getEmail()) + ";" + Exportavel.limpar(curso);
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

    public String detalhes() {
        return String.format("Papel: %s%nNome: %s%nEmail: %s%nCurso: %s%nMatrícula: %d%n",
                getPapel(), getNome(), getEmail(), curso, matricula);
    }

    @Override
    public String toString() {
        return matricula + " - " + getNome();
    }
}
