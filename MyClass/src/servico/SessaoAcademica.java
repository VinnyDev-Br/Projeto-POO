package servico;

import java.io.IOException;
import java.util.ArrayList;
import excecao.AlunoNaoEncontradoException;
import modelo.Aluno;
import modelo.DadosAcademicos;
import modelo.Professor;

public final class SessaoAcademica {
    private DadosAcademicos dados;
    private final GravadorDados gravador;

    public SessaoAcademica(DadosAcademicos dados, GravadorDados gravador) {
        this.dados = dados;
        this.gravador = gravador;
        dados.restaurarContador();
    }

    public Professor getProfessor() {
        return dados.getProfessor();
    }

    ArrayList<Aluno> listar() {
        return dados.listarAlunos();
    }

    Aluno buscar(int matricula) throws AlunoNaoEncontradoException {
        Aluno aluno = dados.consultar(matricula);
        if (aluno == null) {
            throw new AlunoNaoEncontradoException(matricula);
        }
        return aluno;
    }

    void guardar(Aluno aluno) throws IOException {
        DadosAcademicos novos = new DadosAcademicos(dados);
        novos.guardar(aluno);
        confirmar(novos);
    }

    void excluir(int matricula) throws IOException, AlunoNaoEncontradoException {
        buscar(matricula);
        DadosAcademicos novos = new DadosAcademicos(dados);
        novos.remover(matricula);
        confirmar(novos);
    }

    private void confirmar(DadosAcademicos novos) throws IOException {
        // Se a gravação falhar, a sessão continua apontando para a versão anterior.
        gravador.salvar(novos);
        dados = novos;
    }
}
