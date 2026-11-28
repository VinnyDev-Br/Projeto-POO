package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;

public final class DadosAcademicos implements Serializable {
    private static final long serialVersionUID = 1L;
    private final Professor professor;
    private final HashMap<Integer, Aluno> alunos;
    private int proximaMatriculaSalva;

    public DadosAcademicos() {
        professor = new Professor();
        alunos = new HashMap<>();
        proximaMatriculaSalva = 1;
    }

    public DadosAcademicos(DadosAcademicos original) {
        professor = original.professor;
        alunos = new HashMap<>(original.alunos);
        proximaMatriculaSalva = original.proximaMatriculaSalva;
    }

    public Professor getProfessor() {
        return new Professor(professor.getNome(), professor.getDisciplina());
    }

    public Aluno consultar(int matricula) {
        Aluno cadastrado = alunos.get(matricula);
        return cadastrado == null ? null : new Aluno(cadastrado);
    }

    public ArrayList<Aluno> listarAlunos() {
        ArrayList<Integer> matriculas = new ArrayList<>(alunos.keySet());
        Collections.sort(matriculas);
        ArrayList<Aluno> lista = new ArrayList<>();
        for (Integer matricula : matriculas) {
            lista.add(consultar(matricula));
        }
        return lista;
    }

    public void guardar(Aluno aluno) {
        alunos.put(aluno.getMatricula(), new Aluno(aluno));
        proximaMatriculaSalva = Math.max(proximaMatriculaSalva, aluno.getMatricula() + 1);
    }

    public void remover(int matricula) {
        alunos.remove(matricula);
    }

    public void restaurarContador() {
        // static pertence à classe. O valor persistido é um atributo do objeto.
        Aluno.retomarNumeracao(proximaMatriculaSalva);
    }
}
