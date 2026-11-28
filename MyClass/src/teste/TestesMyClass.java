package teste;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import excecao.AlunoNaoEncontradoException;
import excecao.NotaInvalidaException;
import modelo.*;
import persistencia.ArquivoDados;
import persistencia.ExportadorCsv;
import servico.*;

public final class TestesMyClass {
    private static int verificacoes;

    private TestesMyClass() {
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("myclass-teste-");
        try {
            testarModelo();
            testarFrequencia();
            testarServicosEArquivo(pasta);
            testarFalhaDeGravacao();
            testarArquivoIlegivel(pasta);
            System.out.println("Modelo, serviços e arquivos: " + verificacoes + " verificações passaram.");
        } finally {
            limparPastaDeTeste(pasta);
        }
    }

    private static void testarModelo() throws Exception {
        Professor padrao = new Professor();
        Professor parcial = new Professor("Lia");
        Professor completo = new Professor("Ana", "POO");
        verificar(padrao.getPapel().equals("Professor") && parcial.getNome().equals("Lia")
                && completo.getDisciplina().equals("POO"), "Construtores de professor");
        Aluno aluno = new Aluno("  João  ");
        verificar(aluno.getNome().equals("João") && aluno.getTurma().equals(Aluno.TURMA_PADRAO),
                "Nome normalizado e turma padrão");
        esperar(IllegalArgumentException.class, () -> aluno.setNome("  "));
        esperar(IllegalArgumentException.class, () -> aluno.setTurma(null));

        Boletim boletim = aluno.getBoletim();
        Calculavel calculavel = boletim;
        boletim.setNota(1, 0.0);
        verificar(boletim.getNota(1) == 0 && calculavel.calcularMedia() == null, "Zero e campo pendente");
        esperar(NotaInvalidaException.class, () -> boletim.setNota(1, -0.1));
        esperar(NotaInvalidaException.class, () -> boletim.setNota(2, 10.01));
        esperar(NotaInvalidaException.class, () -> boletim.setNota(1, Double.NaN));
        esperar(NotaInvalidaException.class, () -> boletim.setNota(3, Double.POSITIVE_INFINITY));
        esperar(IllegalArgumentException.class, () -> boletim.setNota(4, 5.0));
        boletim.setNota(1, 7.1);
        boletim.setNota(2, 7.8);
        boletim.setNota(3, 6.1);
        verificar(calculavel.calcularMedia() == 7, "Média aritmética no limite exato");
        verificar(aluno.getSituacao() == Situacao.EM_ANDAMENTO, "Sem chamadas permanece em andamento");
        aluno.getFichaFrequencia().registrarFrequencia(true);
        verificar(aluno.getSituacao() == Situacao.APROVADO, "Média 7 aprova");
        boletim.setNota(1, 5.0);
        boletim.setNota(2, 5.0);
        boletim.setNota(3, 5.0);
        verificar(aluno.getSituacao() == Situacao.EM_RECUPERACAO, "Média 5 inicia a recuperação");
        boletim.setNota(1, 4.99);
        verificar(aluno.getSituacao() == Situacao.REPROVADO, "Média abaixo de 5 reprova");
        boletim.setNota(1, null);
        verificar(aluno.getSituacao() == Situacao.EM_ANDAMENTO, "Remover nota reabre o boletim");
    }

    private static void testarFrequencia() throws Exception {
        FichaFrequencia ficha = new FichaFrequencia();
        LocalDate hoje = LocalDate.now();
        verificar(ficha.getPercentual() == null, "Chamada vazia");
        ficha.registrarFrequencia(true);
        verificar(ficha.getRegistros().get(0).getData().equals(hoje), "Sobrecarga com data de hoje");
        ficha.registrarFrequencia(false, hoje, "Atestado");
        verificar(ficha.getPercentual() == 0 && ficha.getRegistros().size() == 1,
                "Falta justificada não vira presença nem cria uma segunda data");
        ficha.registrarFrequencia(true, hoje.minusDays(1));
        verificar(ficha.getPercentual() == 50, "Datas diferentes contam duas aulas");
        verificar(ficha.getRegistros().get(0).getData().isBefore(hoje), "Histórico em ordem cronológica");
        ficha.getRegistros().clear();
        verificar(ficha.getRegistros().size() == 2, "Lista de registros protegida");
        esperar(IllegalArgumentException.class, () -> ficha.registrarFrequencia(true, null));
    }

    private static void testarServicosEArquivo(Path pasta) throws Exception {
        Path caminho = pasta.resolve("myclass.ser");
        int matricula;
        int excluida;
        String nome = "João; \"Lima\"";
        try (ArquivoDados arquivo = new ArquivoDados(caminho)) {
            SessaoAcademica sessao = new SessaoAcademica(arquivo.carregar(), arquivo);
            ServicoAlunos alunos = new ServicoAlunos(sessao);
            ServicoNotas notas = new ServicoNotas(sessao);
            ServicoFrequencia chamada = new ServicoFrequencia(sessao);
            verificar(alunos.listarAlunos().isEmpty(), "Primeira abertura vazia");
            esperar(IOException.class, () -> {
                try (ArquivoDados outro = new ArquivoDados(caminho)) {
                    outro.carregar();
                }
            });
            Aluno original = alunos.cadastrar(nome, "A");
            matricula = original.getMatricula();
            excluida = alunos.cadastrar(nome, "B").getMatricula();
            verificar(matricula != excluida, "Matrículas distintas para homônimos");
            verificar(alunos.buscarAluno("JOÃO").size() == 2, "Busca parcial sem diferenciar maiúsculas");
            verificar(alunos.buscarAluno("joão", "b").get(0).getMatricula() == excluida, "Busca por nome e turma");
            alunos.editar(matricula, nome, "Turma A");
            Aluno copia = alunos.buscarAluno(matricula);
            verificar(copia.equals(original) && copia.hashCode() == original.hashCode(), "Igualdade pela matrícula");
            copia.setNome("Edição sem salvar");
            verificar(alunos.buscarAluno(matricula).getNome().equals(nome), "Consulta devolve cópia");
            verificar(copia.toString().contains("Turma A"), "Descrição no seletor de alunos");
            ArrayList<Pessoa> pessoas = alunos.listarParticipantes();
            verificar(pessoas.get(0).getPapel().equals("Professor") && pessoas.get(1).getPapel().equals("Aluno"),
                    "Papéis por polimorfismo");

            notas.salvarNotas(matricula, 8.0, 6.0, 7.0);
            esperar(NotaInvalidaException.class, () -> notas.salvarNotas(matricula, 9.0, 11.0, 2.0));
            verificar(alunos.buscarAluno(matricula).getBoletim().getNota(1) == 8, "Edição inválida preserva AV1");
            LocalDate d = LocalDate.of(2026, 11, 3);
            chamada.registrarFrequencia(matricula, true, d);
            chamada.registrarFrequencia(matricula, true, d.plusDays(1));
            chamada.registrarFrequencia(matricula, false, d.plusDays(2), "Atestado");
            chamada.registrarFrequencia(matricula, false, d.plusDays(3));
            verificar(alunos.buscarAluno(matricula).getSituacao() == Situacao.REPROVADO, "50% reprova com média 7");
            chamada.registrarFrequencia(matricula, true, d.plusDays(2));
            Aluno corrigido = alunos.buscarAluno(matricula);
            verificar(corrigido.getFichaFrequencia().getPercentual() == 75
                    && corrigido.getSituacao() == Situacao.APROVADO, "Correção na quarta aula chega a 75%");
            chamada.registrarFrequencia(excluida, true);
            alunos.excluir(excluida);
            esperar(AlunoNaoEncontradoException.class, () -> alunos.buscarAluno(excluida));
            esperar(AlunoNaoEncontradoException.class, () -> alunos.excluir(excluida));
        }
        try (ArquivoDados arquivo = new ArquivoDados(caminho)) {
            SessaoAcademica sessao = new SessaoAcademica(arquivo.carregar(), arquivo);
            ServicoAlunos alunos = new ServicoAlunos(sessao);
            Aluno aluno = alunos.buscarAluno(matricula);
            verificar(alunos.listarAlunos().size() == 1 && aluno.getNome().equals(nome), "Reabertura do cadastro");
            verificar(aluno.getBoletim().calcularMedia() == 7 && aluno.getFichaFrequencia().getRegistros().size() == 4,
                    "Notas e histórico sobrevivem à reabertura");
            ArrayList<String[]> linhas = RelatorioAcademico.linhas(alunos.listarAlunos());
            verificar(linhas.get(0)[6].equals("7,00") && linhas.get(0)[7].equals("75,00%"), "Relatório em português");
            Path csv = pasta.resolve("relatorio.csv");
            ExportadorCsv.exportar(csv, RelatorioAcademico.colunas(), linhas);
            String texto = new String(Files.readAllBytes(csv), StandardCharsets.UTF_8);
            verificar(texto.contains("\"João; \"\"Lima\"\"\"") && texto.contains("\"75,00%\";\"Aprovado\""),
                    "CSV com separador, acento e aspas no nome");
            int nova = alunos.cadastrar("Beatriz", "B").getMatricula();
            verificar(nova > excluida, "Matrícula excluída permanece reservada");
        }
    }

    private static void testarFalhaDeGravacao() throws Exception {
        DadosAcademicos dados = new DadosAcademicos();
        Aluno aluno = new Aluno("Bia");
        dados.guardar(aluno);
        // Um gravador substituto permite provocar uma falha sem danificar arquivos.
        SessaoAcademica sessao = new SessaoAcademica(dados, versao -> {
            throw new IOException("Falha simulada");
        });
        ServicoAlunos alunos = new ServicoAlunos(sessao);
        ServicoNotas notas = new ServicoNotas(sessao);
        esperar(IOException.class, () -> alunos.editar(aluno.getMatricula(), "Outro nome", "B"));
        esperar(IOException.class, () -> notas.salvarNotas(aluno.getMatricula(), 10.0, 10.0, 10.0));
        esperar(IOException.class, () -> alunos.excluir(aluno.getMatricula()));
        esperar(IOException.class, () -> alunos.cadastrar("Caio", "B"));
        Aluno preservado = alunos.buscarAluno(aluno.getMatricula());
        verificar(alunos.listarAlunos().size() == 1 && preservado.getNome().equals("Bia")
                && preservado.getBoletim().calcularMedia() == null, "Falha no disco preserva a sessão anterior");
    }

    private static void testarArquivoIlegivel(Path pasta) throws Exception {
        Path caminho = pasta.resolve("ilegivel.ser");
        byte[] original = {1, 2, 3};
        Files.write(caminho, original);
        try (ArquivoDados arquivo = new ArquivoDados(caminho)) {
            esperar(IOException.class, () -> arquivo.carregar());
        }
        verificar(Arrays.equals(original, Files.readAllBytes(caminho)), "Arquivo ilegível preservado");
    }

    static void limparPastaDeTeste(Path pasta) throws IOException {
        try (DirectoryStream<Path> arquivos = Files.newDirectoryStream(pasta)) {
            for (Path arquivo : arquivos) {
                Files.delete(arquivo);
            }
        }
        Files.delete(pasta);
    }

    private interface Acao {
        void executar() throws Exception;
    }

    private static void esperar(Class<? extends Exception> tipo, Acao acao) throws Exception {
        try {
            acao.executar();
        } catch (Exception e) {
            verificar(tipo.isInstance(e), "Exceção esperada: " + tipo.getSimpleName());
            return;
        }
        throw new AssertionError("A operação deveria lançar " + tipo.getSimpleName());
    }

    private static void verificar(boolean condicao, String caso) {
        if (!condicao) {
            throw new AssertionError(caso);
        }
        verificacoes++;
    }
}
