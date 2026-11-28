package sistema;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

import dados.BancoDados;
import dados.GerenciadorDados;
import excecoes.AlunoDuplicadoException;
import excecoes.AlunoNaoEncontradoException;
import excecoes.DadosInvalidosException;
import modelo.Aluno;
import modelo.Aula;
import modelo.Exportavel;
import modelo.Pessoa;
import modelo.Professor;
import modelo.RegistroFrequencia;
import modelo.StatusPresenca;
import modelo.Turma;

public class SistemaMyClass {
    public static final double LIMITE_FALTAS = 0.25;

    private final Professor professor;
    private final String arquivo;
    private BancoDados banco;

    public SistemaMyClass(Professor professor) {
        this.professor = professor;
        this.arquivo = "dados_" + professor.getLogin() + ".dat";
        banco = GerenciadorDados.carregar(arquivo);
        Aluno.setContador(banco.getProximaMatricula());
    }

    private void persistir() {
        banco.setProximaMatricula(Aluno.getContador());
        GerenciadorDados.salvar(banco, arquivo);
    }

    public void salvar() {
        persistir();
    }

    public Professor getProfessor() {
        return professor;
    }

    public ArrayList<Aluno> getAlunos() {
        return new ArrayList<>(banco.getAlunos());
    }

    public Aluno cadastrarAluno(String nome, String email, String curso)
            throws DadosInvalidosException, AlunoDuplicadoException {
        verificarEmailDuplicado(email, null);
        Aluno aluno;
        try {
            aluno = new Aluno(nome, email, curso);
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException(e.getMessage());
        }
        banco.getAlunos().add(aluno);
        persistir();
        return aluno;
    }

    public void editarAluno(Aluno aluno, String nome, String email, String curso)
            throws DadosInvalidosException, AlunoDuplicadoException {
        verificarEmailDuplicado(email, aluno);
        String nomeAntigo = aluno.getNome();
        String emailAntigo = aluno.getEmail();
        String cursoAntigo = aluno.getCurso();
        try {
            aluno.setNome(nome);
            aluno.setEmail(email);
            aluno.setCurso(curso);
        } catch (IllegalArgumentException e) {
            aluno.setNome(nomeAntigo);
            aluno.setEmail(emailAntigo);
            aluno.setCurso(cursoAntigo);
            throw new DadosInvalidosException(e.getMessage());
        }
        persistir();
    }

    private void verificarEmailDuplicado(String email, Aluno ignorar) throws AlunoDuplicadoException {
        if (email == null || email.trim().isEmpty()) {
            return;
        }
        for (Aluno a : banco.getAlunos()) {
            if (a != ignorar && email.trim().equalsIgnoreCase(a.getEmail())) {
                throw new AlunoDuplicadoException("Já existe um aluno com o e-mail " + email.trim() + ".");
            }
        }
    }

    public void removerAluno(Aluno aluno) {
        banco.getAlunos().remove(aluno);
        for (Turma t : banco.getTurmas()) {
            t.removerAluno(aluno);
        }
        banco.getRegistros().removeIf(r -> r.getAluno().equals(aluno));
        persistir();
    }

    public Aluno buscarAluno(int matricula) throws AlunoNaoEncontradoException {
        for (Aluno a : banco.getAlunos()) {
            if (a.getMatricula() == matricula) {
                return a;
            }
        }
        throw new AlunoNaoEncontradoException("Nenhum aluno com a matrícula " + matricula + ".");
    }

    public ArrayList<Aluno> buscarAluno(String trechoNome) {
        ArrayList<Aluno> encontrados = new ArrayList<>();
        for (Aluno a : banco.getAlunos()) {
            if (a.getNome().toLowerCase().contains(trechoNome.trim().toLowerCase())) {
                encontrados.add(a);
            }
        }
        return encontrados;
    }

    public ArrayList<Pessoa> getPessoas() {
        ArrayList<Pessoa> pessoas = new ArrayList<>();
        pessoas.add(professor);
        pessoas.addAll(banco.getAlunos());
        return pessoas;
    }

    public ArrayList<Turma> getTurmas() {
        return new ArrayList<>(banco.getTurmas());
    }

    public Turma criarTurma(String nome) throws DadosInvalidosException {
        Turma turma;
        try {
            turma = new Turma(nome);
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException(e.getMessage());
        }
        if (banco.getTurmas().contains(turma)) {
            throw new DadosInvalidosException("Já existe uma turma chamada \"" + turma.getNome() + "\".");
        }
        banco.getTurmas().add(turma);
        persistir();
        return turma;
    }

    public void removerTurma(Turma turma) {
        banco.getTurmas().remove(turma);
        banco.getRegistros().removeIf(r -> r.getAula().getTurma().equals(turma));
        banco.getAulas().removeIf(a -> a.getTurma().equals(turma));
        persistir();
    }

    public void matricularNaTurma(Turma turma, Aluno aluno) {
        turma.adicionarAluno(aluno);
        persistir();
    }

    public void removerDaTurma(Turma turma, Aluno aluno) {
        turma.removerAluno(aluno);
        persistir();
    }

    public Aula buscarAula(Turma turma, LocalDate data) {
        for (Aula a : banco.getAulas()) {
            if (a.getTurma().equals(turma) && a.getData().equals(data)) {
                return a;
            }
        }
        return null;
    }

    public Aula criarAula(Turma turma, LocalDate data, String descricao) {
        Aula aula = new Aula(turma, data, descricao);
        banco.getAulas().add(aula);
        persistir();
        return aula;
    }

    private RegistroFrequencia buscarRegistro(Aluno aluno, Aula aula) {
        for (RegistroFrequencia r : banco.getRegistros()) {
            if (r.getAluno().equals(aluno) && r.getAula() == aula) {
                return r;
            }
        }
        return null;
    }

    private void registrar(Aluno aluno, Aula aula, StatusPresenca status) {
        RegistroFrequencia existente = buscarRegistro(aluno, aula);
        if (existente != null) {
            existente.setStatus(status);
        } else {
            banco.getRegistros().add(new RegistroFrequencia(aluno, aula, status));
        }
    }

    public void registrarFrequencia(Aluno aluno, Aula aula, StatusPresenca status) {
        registrar(aluno, aula, status);
        persistir();
    }

    public void registrarFrequencia(int matricula, Aula aula, StatusPresenca status)
            throws AlunoNaoEncontradoException {
        registrar(buscarAluno(matricula), aula, status);
        persistir();
    }

    public StatusPresenca getStatus(Aluno aluno, Aula aula) {
        RegistroFrequencia r = buscarRegistro(aluno, aula);
        return (r == null) ? null : r.getStatus();
    }

    private ArrayList<RegistroFrequencia> registrosDo(Aluno aluno, Turma turma) {
        ArrayList<RegistroFrequencia> lista = new ArrayList<>();
        for (RegistroFrequencia r : banco.getRegistros()) {
            if (r.getAluno().equals(aluno) && (turma == null || r.getAula().getTurma().equals(turma))) {
                lista.add(r);
            }
        }
        return lista;
    }

    public int contar(Aluno aluno, StatusPresenca status, Turma turma) {
        int total = 0;
        for (RegistroFrequencia r : registrosDo(aluno, turma)) {
            if (r.getStatus() == status) {
                total++;
            }
        }
        return total;
    }

    public int totalAulas(Aluno aluno, Turma turma) {
        return registrosDo(aluno, turma).size();
    }

    public double percentualPresenca(Aluno aluno, Turma turma) {
        int total = totalAulas(aluno, turma);
        if (total == 0) {
            return 100.0;
        }
        return 100.0 * (total - contar(aluno, StatusPresenca.FALTA, turma)) / total;
    }

    public String situacao(Aluno aluno, Turma turma) {
        int total = totalAulas(aluno, turma);
        if (total == 0) {
            return "Sem registros";
        }
        double faltas = (double) contar(aluno, StatusPresenca.FALTA, turma) / total;
        return (faltas > LIMITE_FALTAS) ? "Reprovado por falta" : "Regular";
    }

    public void exportarAlunosCSV(File destino) throws IOException {
        GerenciadorDados.exportarCSV(banco.getAlunos(), "Matricula;Nome;Email;Curso", destino);
    }

    public void exportarFrequenciaCSV(File destino, Turma turma) throws IOException {
        ArrayList<Exportavel> linhas = new ArrayList<>();
        for (RegistroFrequencia r : banco.getRegistros()) {
            if (turma == null || r.getAula().getTurma().equals(turma)) {
                linhas.add(r);
            }
        }
        GerenciadorDados.exportarCSV(linhas, "Turma;Data;Matricula;Nome;Status", destino);
    }
}
