package servico;

import java.io.IOException;
import java.time.LocalDate;
import excecao.AlunoNaoEncontradoException;
import modelo.Aluno;

public final class ServicoFrequencia {
    private final SessaoAcademica sessao;

    public ServicoFrequencia(SessaoAcademica sessao) {
        this.sessao = sessao;
    }

    public void registrarFrequencia(int matricula, boolean presente)
            throws IOException, AlunoNaoEncontradoException {
        registrarFrequencia(matricula, presente, LocalDate.now());
    }

    public void registrarFrequencia(int matricula, boolean presente, LocalDate data)
            throws IOException, AlunoNaoEncontradoException {
        registrarFrequencia(matricula, presente, data, "");
    }

    public void registrarFrequencia(int matricula, boolean presente, LocalDate data,
            String justificativa) throws IOException, AlunoNaoEncontradoException {
        Aluno aluno = sessao.buscar(matricula);
        aluno.getFichaFrequencia().registrarFrequencia(presente, data, justificativa);
        sessao.guardar(aluno);
    }
}
