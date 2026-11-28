package dados;

import java.io.Serializable;
import java.util.ArrayList;

import modelo.Aluno;
import modelo.Aula;
import modelo.RegistroFrequencia;
import modelo.Turma;

public class BancoDados implements Serializable {
    private static final long serialVersionUID = 2L;

    private ArrayList<Aluno> alunos = new ArrayList<>();
    private ArrayList<Turma> turmas = new ArrayList<>();
    private ArrayList<Aula> aulas = new ArrayList<>();
    private ArrayList<RegistroFrequencia> registros = new ArrayList<>();
    private int proximaMatricula = 1;

    public ArrayList<Aluno> getAlunos() { return alunos; }
    public ArrayList<Turma> getTurmas() { return turmas; }
    public ArrayList<Aula> getAulas() { return aulas; }
    public ArrayList<RegistroFrequencia> getRegistros() { return registros; }
    public int getProximaMatricula() { return proximaMatricula; }
    public void setProximaMatricula(int proximaMatricula) { this.proximaMatricula = proximaMatricula; }
}
