package servico;

import java.io.IOException;
import excecao.AlunoNaoEncontradoException;
import modelo.Aluno;
import modelo.Boletim;

public final class ServicoNotas {
    private final SessaoAcademica sessao;

    public ServicoNotas(SessaoAcademica sessao) {
        this.sessao = sessao;
    }

    public void salvarNotas(int matricula, Double av1, Double av2, Double av3)
            throws IOException, AlunoNaoEncontradoException {
        Aluno aluno = sessao.buscar(matricula);
        Boletim boletim = aluno.getBoletim();
        boletim.setNota(1, av1);
        boletim.setNota(2, av2);
        boletim.setNota(3, av3);
        sessao.guardar(aluno);
    }
}
