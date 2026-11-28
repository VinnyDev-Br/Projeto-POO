package servico;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;
import excecao.AlunoNaoEncontradoException;
import modelo.Aluno;
import modelo.Pessoa;

public final class ServicoAlunos {
    private final SessaoAcademica sessao;

    public ServicoAlunos(SessaoAcademica sessao) {
        this.sessao = sessao;
    }

    public Aluno cadastrar(String nome, String turma) throws IOException {
        Aluno aluno = new Aluno(nome, turma);
        sessao.guardar(aluno);
        return aluno;
    }

    public ArrayList<Aluno> listarAlunos() {
        return sessao.listar();
    }

    // Sobrecarga: matrícula é única, enquanto um nome pode ter vários resultados.
    public Aluno buscarAluno(int matricula) throws AlunoNaoEncontradoException {
        return sessao.buscar(matricula);
    }

    public ArrayList<Aluno> buscarAluno(String nome) {
        String trecho = nome == null ? "" : nome.trim().toLowerCase(Locale.ROOT);
        ArrayList<Aluno> encontrados = new ArrayList<>();
        for (Aluno aluno : listarAlunos()) {
            if (aluno.getNome().toLowerCase(Locale.ROOT).contains(trecho)) {
                encontrados.add(aluno);
            }
        }
        return encontrados;
    }

    public ArrayList<Aluno> buscarAluno(String nome, String turma) {
        if (turma == null || turma.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a turma da busca.");
        }
        String turmaProcurada = turma.trim();
        ArrayList<Aluno> encontrados = new ArrayList<>();
        for (Aluno aluno : buscarAluno(nome)) {
            if (aluno.getTurma().equalsIgnoreCase(turmaProcurada)) {
                encontrados.add(aluno);
            }
        }
        return encontrados;
    }

    public void editar(int matricula, String nome, String turma)
            throws IOException, AlunoNaoEncontradoException {
        Aluno aluno = buscarAluno(matricula);
        aluno.setNome(nome);
        aluno.setTurma(turma);
        sessao.guardar(aluno);
    }

    public void excluir(int matricula) throws IOException, AlunoNaoEncontradoException {
        sessao.excluir(matricula);
    }

    public ArrayList<Pessoa> listarParticipantes() {
        ArrayList<Pessoa> pessoas = new ArrayList<>();
        pessoas.add(sessao.getProfessor());
        pessoas.addAll(listarAlunos());
        return pessoas;
    }
}
