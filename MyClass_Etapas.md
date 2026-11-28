# MyClass · Código completo por etapa

Caderno de implementação em português para o projeto do Eclipse. Os caminhos são relativos à pasta MyClass. Cada arquivo aparece por inteiro na etapa em que entra no projeto. As etapas são cumulativas.

## Índice

- [Etapa A · Modelo e regras de negócio](#etapa-a) · [Rastreabilidade](#rastreio-a)
- [Etapa B · Persistência local e exportação](#etapa-b) · [Rastreabilidade](#rastreio-b)
- [Etapa C · Interface gráfica Swing](#etapa-c) · [Rastreabilidade](#rastreio-c)
- [Etapa D · Integração e testes](#etapa-d) · [Rastreabilidade](#rastreio-d)

As tabelas ao final de cada etapa acompanham os 12 requisitos e a interface Java extra. “Parcial” indica qual parte já compila e onde o restante entra no projeto.

<a id="etapa-a"></a>

## Etapa A · Modelo e regras de negócio

Comece por Pessoa, Aluno, Boletim e FichaFrequencia. Acompanhe, depois, uma edição por ServicoNotas.salvarNotas() até SessaoAcademica.confirmar(). Esta etapa compila como um conjunto de classes Java e define a interface que a próxima etapa implementa.

### `.project`

Identifica o projeto MyClass e o compilador Java do Eclipse.

````xml
<?xml version="1.0" encoding="UTF-8"?>
<projectDescription>
    <name>MyClass</name>
    <comment>Diário de classe local em Java e Swing</comment>
    <projects/>
    <buildSpec>
        <buildCommand>
            <name>org.eclipse.jdt.core.javabuilder</name>
            <arguments/>
        </buildCommand>
    </buildSpec>
    <natures>
        <nature>org.eclipse.jdt.core.javanature</nature>
    </natures>
</projectDescription>
````

### `.classpath`

Usa o Java instalado no ambiente, a pasta de fontes src e a pasta de saída bin.

````xml
<?xml version="1.0" encoding="UTF-8"?>
<classpath>
    <classpathentry kind="src" path="src"/>
    <classpathentry kind="con" path="org.eclipse.jdt.launching.JRE_CONTAINER"/>
    <classpathentry kind="output" path="bin"/>
</classpath>
````

### `.settings/org.eclipse.core.resources.prefs`

Define UTF-8 para preservar os acentos.

````properties
eclipse.preferences.version=1
encoding/<project>=UTF-8
````

### `.settings/org.eclipse.jdt.core.prefs`

Define o nível de linguagem e a versão do bytecode.

````properties
eclipse.preferences.version=1
org.eclipse.jdt.core.compiler.codegen.targetPlatform=1.8
org.eclipse.jdt.core.compiler.compliance=1.8
org.eclipse.jdt.core.compiler.source=1.8
````

### `src/modelo/Pessoa.java`

A classe abstrata concentra o nome e sua validação. Cada subclasse concretiza getPapel().

````java
package modelo;

import java.io.Serializable;

// Classe abstrata: toda pessoa tem nome, e cada subclasse informa seu papel.
public abstract class Pessoa implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nome;

    protected Pessoa(String nome) {
        setNome(nome);
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe o nome.");
        }
        this.nome = nome.trim();
    }

    public abstract String getPapel();
}
````

### `src/modelo/Professor.java`

Os três construtores encadeiam os valores padrão. O professor local aparece na consulta de participantes.

````java
package modelo;

public final class Professor extends Pessoa {
    private static final long serialVersionUID = 1L;
    private final String disciplina;

    // Sobrecarga de construtores: os dois menores delegam ao completo.
    public Professor() {
        this("Professor responsável");
    }

    public Professor(String nome) {
        this(nome, "Programação Orientada a Objetos");
    }

    public Professor(String nome, String disciplina) {
        super(nome);
        if (disciplina == null || disciplina.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a disciplina.");
        }
        this.disciplina = disciplina.trim();
    }

    public String getDisciplina() {
        return disciplina;
    }

    @Override
    public String getPapel() {
        return "Professor";
    }
}
````

### `src/excecao/NotaInvalidaException.java`

O erro de domínio identifica a avaliação que recebeu uma nota inválida.

````java
package excecao;

public class NotaInvalidaException extends IllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public NotaInvalidaException(int avaliacao) {
        super("A nota da AV" + avaliacao + " deve estar entre 0 e 10.");
    }
}
````

### `src/excecao/AlunoNaoEncontradoException.java`

A busca por uma matrícula inexistente informa a matrícula na exceção.

````java
package excecao;

public class AlunoNaoEncontradoException extends Exception {
    private static final long serialVersionUID = 1L;

    public AlunoNaoEncontradoException(int matricula) {
        super("Nenhum aluno encontrado com a matrícula " + matricula + ".");
    }
}
````

### `src/modelo/Calculavel.java`

Esta interface permite pedir uma média por meio de um contrato.

````java
package modelo;

// Contrato do boletim. A média fica pendente até as três notas existirem.
public interface Calculavel {
    Double calcularMedia();
}
````

### `src/modelo/Boletim.java`

O vetor de três posições guarda notas opcionais. O boletim valida os valores e calcula a média.

````java
package modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import excecao.NotaInvalidaException;

public final class Boletim implements Calculavel, Serializable {
    private static final long serialVersionUID = 1L;
    public static final int QUANTIDADE_AVALIACOES = 3;
    private final Double[] notas;

    public Boletim() {
        notas = new Double[QUANTIDADE_AVALIACOES];
    }

    Boletim(Boletim original) {
        notas = original.notas.clone();
    }

    public Double getNota(int avaliacao) {
        return notas[indice(avaliacao)];
    }

    // null representa uma avaliação pendente. Zero é uma nota válida.
    public void setNota(int avaliacao, Double nota) {
        int posicao = indice(avaliacao);
        if (nota != null && (!Double.isFinite(nota) || nota < 0 || nota > 10)) {
            throw new NotaInvalidaException(avaliacao);
        }
        notas[posicao] = nota;
    }

    @Override
    public Double calcularMedia() {
        // Soma decimal para que três notas decimais com total 21 deem média 7.
        BigDecimal soma = BigDecimal.ZERO;
        for (Double nota : notas) {
            if (nota == null) {
                return null;
            }
            soma = soma.add(BigDecimal.valueOf(nota));
        }
        return soma.doubleValue() / QUANTIDADE_AVALIACOES;
    }

    private int indice(int avaliacao) {
        if (avaliacao < 1 || avaliacao > QUANTIDADE_AVALIACOES) {
            throw new IllegalArgumentException("Escolha AV1, AV2 ou AV3.");
        }
        return avaliacao - 1;
    }

}
````

### `src/modelo/RegistroFrequencia.java`

Uma ocorrência guarda data, presença e justificativa. Uma correção substitui a ocorrência inteira.

````java
package modelo;

import java.io.Serializable;
import java.time.LocalDate;

public final class RegistroFrequencia implements Serializable {
    private static final long serialVersionUID = 1L;
    private final LocalDate data;
    private final boolean presente;
    private final String justificativa;

    public RegistroFrequencia(LocalDate data, boolean presente, String justificativa) {
        if (data == null) {
            throw new IllegalArgumentException("Informe a data da chamada.");
        }
        this.data = data;
        this.presente = presente;
        this.justificativa = justificativa == null ? "" : justificativa.trim();
    }

    public LocalDate getData() {
        return data;
    }

    public boolean isPresente() {
        return presente;
    }

    public String getJustificativa() {
        return justificativa;
    }
}
````

### `src/modelo/FichaFrequencia.java`

As três sobrecargas convergem para uma chamada por data. A ficha conta presenças e protege a lista do histórico.

````java
package modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;

public final class FichaFrequencia implements Serializable {
    private static final long serialVersionUID = 1L;
    private final ArrayList<RegistroFrequencia> registros;
    private double percentual;

    public FichaFrequencia() {
        registros = new ArrayList<>();
    }

    FichaFrequencia(FichaFrequencia original) {
        // Os registros são imutáveis. Só a lista precisa de uma cópia nova.
        registros = new ArrayList<>(original.registros);
        percentual = original.percentual;
    }

    public ArrayList<RegistroFrequencia> getRegistros() {
        return new ArrayList<>(registros);
    }

    public Double getPercentual() {
        return registros.isEmpty() ? null : percentual;
    }

    private void setPercentual(double percentual) {
        if (!Double.isFinite(percentual) || percentual < 0 || percentual > 100) {
            throw new IllegalArgumentException("A frequência deve estar entre 0% e 100%.");
        }
        this.percentual = percentual;
    }

    // Sobrecarga: todas as entradas chegam à mesma regra de uma chamada por data.
    public void registrarFrequencia(boolean presente) {
        registrarFrequencia(presente, LocalDate.now());
    }

    public void registrarFrequencia(boolean presente, LocalDate data) {
        registrarFrequencia(presente, data, "");
    }

    public void registrarFrequencia(boolean presente, LocalDate data, String justificativa) {
        RegistroFrequencia novo = new RegistroFrequencia(data, presente, justificativa);
        for (int i = 0; i < registros.size(); i++) {
            if (registros.get(i).getData().equals(data)) {
                registros.set(i, novo);
                recalcularPercentual();
                return;
            }
        }
        registros.add(novo);
        registros.sort(Comparator.comparing(RegistroFrequencia::getData));
        recalcularPercentual();
    }

    private void recalcularPercentual() {
        int presencas = 0;
        for (RegistroFrequencia registro : registros) {
            if (registro.isPresente()) {
                presencas++;
            }
        }
        setPercentual(100.0 * presencas / registros.size());
    }
}
````

### `src/modelo/Situacao.java`

A enumeração reúne os resultados escolares e o estado provisório usado durante os lançamentos.

````java
package modelo;

public enum Situacao {
    EM_ANDAMENTO("Em andamento"),
    APROVADO("Aprovado"),
    EM_RECUPERACAO("Em recuperação"),
    REPROVADO("Reprovado");

    private final String descricao;

    Situacao(String descricao) {
        this.descricao = descricao;
    }

    @Override
    public String toString() {
        return descricao;
    }
}
````

### `src/modelo/Aluno.java`

O aluno reúne as duas fichas e decide a situação. Sua matrícula serve de identidade ao editar e ao selecionar na tela.

````java
package modelo;

public final class Aluno extends Pessoa {
    private static final long serialVersionUID = 1L;
    public static final String TURMA_PADRAO = "Turma A";
    private static int proximaMatricula = 1;

    private final int matricula;
    private String turma;
    private final Boletim boletim;
    private final FichaFrequencia fichaFrequencia;

    public Aluno(String nome) {
        this(nome, TURMA_PADRAO);
    }

    public Aluno(String nome, String turma) {
        super(nome);
        setTurma(turma);
        matricula = proximaMatricula++;
        boletim = new Boletim();
        fichaFrequencia = new FichaFrequencia();
    }

    // A cópia para edição preserva a matrícula e as fichas do mesmo aluno.
    Aluno(Aluno original) {
        super(original.getNome());
        matricula = original.matricula;
        turma = original.turma;
        boletim = new Boletim(original.boletim);
        fichaFrequencia = new FichaFrequencia(original.fichaFrequencia);
    }

    static void retomarNumeracao(int proxima) {
        proximaMatricula = Math.max(proximaMatricula, proxima);
    }

    public int getMatricula() {
        return matricula;
    }

    public String getTurma() {
        return turma;
    }

    public void setTurma(String turma) {
        if (turma == null || turma.trim().isEmpty()) {
            throw new IllegalArgumentException("Informe a turma.");
        }
        this.turma = turma.trim();
    }

    public Boletim getBoletim() {
        return boletim;
    }

    public FichaFrequencia getFichaFrequencia() {
        return fichaFrequencia;
    }

    public Situacao getSituacao() {
        Double media = boletim.calcularMedia();
        Double frequencia = fichaFrequencia.getPercentual();
        if (media == null || frequencia == null) {
            return Situacao.EM_ANDAMENTO;
        }
        if (frequencia < 75 || media < 5) {
            return Situacao.REPROVADO;
        }
        return media >= 7 ? Situacao.APROVADO : Situacao.EM_RECUPERACAO;
    }

    @Override
    public String getPapel() {
        return "Aluno";
    }

    @Override
    public String toString() {
        return matricula + " · " + getNome() + " · " + turma;
    }

    // A identidade permanece a mesma quando o professor corrige nome ou turma.
    @Override
    public boolean equals(Object outro) {
        if (!(outro instanceof Aluno)) {
            return false;
        }
        Aluno aluno = (Aluno) outro;
        return matricula == aluno.matricula;
    }

    @Override
    public int hashCode() {
        return Integer.hashCode(matricula);
    }
}
````

### `src/modelo/DadosAcademicos.java`

O mapa indexa alunos por matrícula. As consultas devolvem cópias e a listagem ordena as matrículas.

````java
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
````

### `src/servico/GravadorDados.java`

A sessão pede a gravação por esta interface. O arquivo concreto entra na etapa B.

````java
package servico;

import java.io.IOException;
import modelo.DadosAcademicos;

// O serviço conhece o contrato de gravação. O formato .ser fica na persistência.
public interface GravadorDados {
    void salvar(DadosAcademicos dados) throws IOException;
}
````

### `src/servico/SessaoAcademica.java`

Os três serviços compartilham um cadastro. Uma edição só entra na sessão depois de salva.

````java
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
````

### `src/servico/ServicoAlunos.java`

Concentra CRUD, três assinaturas para buscar e a montagem da lista de Pessoa.

````java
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
````

### `src/servico/ServicoNotas.java`

Recebe os três campos e valida todos antes de confirmar uma única edição.

````java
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
````

### `src/servico/ServicoFrequencia.java`

Localiza a matrícula e encaminha a chamada da data à ficha do aluno.

````java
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
````

### `src/servico/RelatorioAcademico.java`

Produz o cabeçalho e as linhas que alimentarão a tabela e o CSV. A média só é arredondada para exibição.

````java
package servico;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import modelo.Aluno;
import modelo.Boletim;

public final class RelatorioAcademico {
    private static final Locale PORTUGUES = Locale.forLanguageTag("pt-BR");

    private RelatorioAcademico() {
    }

    public static String[] colunas() {
        return new String[]{"Matrícula", "Nome", "Turma", "AV1", "AV2", "AV3",
                "Média", "Frequência", "Situação"};
    }

    public static ArrayList<String[]> linhas(List<Aluno> alunos) {
        ArrayList<String[]> linhas = new ArrayList<>();
        for (Aluno aluno : alunos) {
            Boletim boletim = aluno.getBoletim();
            linhas.add(new String[]{
                String.valueOf(aluno.getMatricula()), aluno.getNome(), aluno.getTurma(),
                formatarNota(boletim.getNota(1)), formatarNota(boletim.getNota(2)),
                formatarNota(boletim.getNota(3)), formatarMedia(boletim.calcularMedia()),
                formatarFrequencia(aluno.getFichaFrequencia().getPercentual()),
                aluno.getSituacao().toString()
            });
        }
        return linhas;
    }

    public static String formatarNota(Double nota) {
        if (nota == null) {
            return "—";
        }
        return BigDecimal.valueOf(nota).stripTrailingZeros().toPlainString().replace('.', ',');
    }

    public static String formatarMedia(Double media) {
        return media == null ? "—" : String.format(PORTUGUES, "%.2f", media);
    }

    public static String formatarFrequencia(Double percentual) {
        return percentual == null ? "—" : String.format(PORTUGUES, "%.2f%%", percentual);
    }
}
````

<a id="rastreio-a"></a>

### Rastreabilidade ao fim da etapa A

O modelo diferencia ausência de nota, nota zero e ausência de chamadas. A mesma operação de busca tem três assinaturas e cada aluno reúne seu boletim e sua ficha de frequência.

| Nº | Requisito | Estado | Classe e método ou trabalho previsto |
|---|---|---|---|
| 1 | Herança | Atendido | Aluno e Professor estendem Pessoa. |
| 2 | Classe e método abstratos | Atendido | Pessoa e Pessoa.getPapel(). |
| 3 | Sobrescrita | Atendido | Aluno.toString(), equals(), hashCode() e getPapel(). Professor.getPapel() também sobrescreve a declaração abstrata. |
| 4 | Sobrecarga de métodos | Atendido | ServicoAlunos.buscarAluno(int), buscarAluno(String) e buscarAluno(String, String). FichaFrequencia.registrarFrequencia(boolean), registrarFrequencia(boolean, LocalDate) e registrarFrequencia(boolean, LocalDate, String). |
| 5 | Construtores | Atendido | Professor(), Professor(String) e Professor(String, String). Aluno(String) e Aluno(String, String). |
| 6 | Encapsulamento e validação | Atendido | Pessoa.setNome(), Boletim.setNota() e FichaFrequencia.setPercentual(). A matrícula é final e o percentual é atualizado dentro da ficha. |
| 7 | Atributo de classe | Atendido | Aluno.proximaMatricula e Aluno(String, String). DadosAcademicos.guardar() conserva a próxima matrícula e restaurarContador() retoma a sequência. |
| 8 | Polimorfismo | Parcial | A lista de Pessoa e as duas implementações de getPapel() já existem. A chamada por uma referência Pessoa aparecerá em TelaPrincipal.mostrarParticipantes() na etapa C. |
| 9 | Vetor e coleções | Atendido | Boletim.notas é um vetor. DadosAcademicos.guardar()/consultar() usam HashMap&lt;Integer, Aluno&gt;. FichaFrequencia.getRegistros() devolve um ArrayList. |
| 10 | Interface gráfica Swing | Previsto para C | A etapa C acrescenta JFrame, JTable, menus, os formulários e JOptionPane. |
| 11 | Exceções personalizadas e tratamento | Parcial | Boletim.setNota() lança NotaInvalidaException e SessaoAcademica.buscar() lança AlunoNaoEncontradoException. Tratamento de arquivos em B e da interface em C. |
| 12 | Manipulação de arquivos | Previsto para B e C | GravadorDados.salvar() define o contrato. A leitura e a escrita reais entram em B e a abertura automática em C. |
| 13 | Interface Java — extra | Atendido | Calculavel.calcularMedia() é implementado por Boletim. GravadorDados define o contrato do serviço de gravação. |

<a id="etapa-b"></a>

## Etapa B · Persistência local e exportação

Acrescente estes três arquivos à etapa A. O .ser salva a base completa e a próxima matrícula. O CSV recebe as linhas formatadas para consulta em planilha. A gravação usa um temporário no mesmo diretório antes de substituir o destino.

### `src/persistencia/ArquivosLocais.java`

Conclui a substituição de um arquivo pronto. O .ser e o CSV usam o mesmo procedimento.

````java
package persistencia;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class ArquivosLocais {
    private ArquivosLocais() {
    }

    static void concluirGravacao(Path temporario, Path destino) throws IOException {
        // O arquivo de destino só é substituído depois de o temporário estar completo.
        try {
            Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
````

### `src/persistencia/ArquivoDados.java`

Lê e grava o estado completo usando serialização. Mantém uma única instância gravadora para a mesma base.

````java
package persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import modelo.DadosAcademicos;
import servico.GravadorDados;

public final class ArquivoDados implements GravadorDados, AutoCloseable {
    private final Path arquivo;
    private final FileChannel canalDeUso;

    public ArquivoDados(Path arquivo) throws IOException {
        this.arquivo = arquivo.toAbsolutePath().normalize();
        Files.createDirectories(this.arquivo.getParent());
        Path caminhoDaTrava = this.arquivo.resolveSibling(this.arquivo.getFileName() + ".lock");
        canalDeUso = FileChannel.open(caminhoDaTrava,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            if (canalDeUso.tryLock() == null) {
                throw new IOException("O cadastro já está aberto em outra janela do MyClass.");
            }
        } catch (OverlappingFileLockException e) {
            canalDeUso.close();
            throw new IOException("O cadastro já está em uso.", e);
        } catch (IOException e) {
            canalDeUso.close();
            throw e;
        }
    }

    public DadosAcademicos carregar() throws IOException {
        try (InputStream fluxo = Files.newInputStream(arquivo);
             ObjectInputStream entrada = new ObjectInputStream(fluxo)) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof DadosAcademicos)) {
                throw new IOException("O arquivo não contém um cadastro do MyClass.");
            }
            return (DadosAcademicos) objeto;
        } catch (NoSuchFileException e) {
            return new DadosAcademicos(); // Primeira execução do programa.
        } catch (IOException | ClassNotFoundException e) {
            throw new IOException("Falha ao ler " + arquivo + ". O cadastro foi preservado.", e);
        }
    }

    @Override
    public void salvar(DadosAcademicos dados) throws IOException {
        Path temporario = Files.createTempFile(arquivo.getParent(), "myclass-", ".tmp");
        try {
            try (OutputStream fluxo = Files.newOutputStream(temporario);
                 ObjectOutputStream saida = new ObjectOutputStream(fluxo)) {
                saida.writeObject(dados);
            }
            ArquivosLocais.concluirGravacao(temporario, arquivo);
        } catch (IOException e) {
            throw new IOException("Falha ao salvar o cadastro em " + arquivo + ".", e);
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    public Path getCaminho() {
        return arquivo;
    }

    @Override
    public void close() throws IOException {
        // O fechamento do canal também libera a trava para a próxima execução.
        canalDeUso.close();
    }
}
````

### `src/persistencia/ExportadorCsv.java`

Grava em UTF-8 e preserva os limites dos campos mesmo com aspas, quebras de linha e ponto e vírgula.

````java
package persistencia;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class ExportadorCsv {
    private ExportadorCsv() {
    }

    public static void exportar(Path destino, String[] cabecalho, List<String[]> linhas)
            throws IOException {
        Path arquivo = destino.toAbsolutePath().normalize();
        Path temporario = Files.createTempFile(arquivo.getParent(), "relatorio-", ".tmp");
        try {
            try (BufferedWriter saida = Files.newBufferedWriter(temporario, StandardCharsets.UTF_8)) {
                escreverLinha(saida, cabecalho);
                for (String[] linha : linhas) {
                    escreverLinha(saida, linha);
                }
            }
            ArquivosLocais.concluirGravacao(temporario, arquivo);
        } catch (IOException e) {
            throw new IOException("Falha ao exportar o relatório para " + arquivo + ".", e);
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    private static void escreverLinha(BufferedWriter saida, String[] campos) throws IOException {
        for (int i = 0; i < campos.length; i++) {
            if (i > 0) {
                saida.write(';');
            }
            // Entre aspas, ponto e vírgula e quebra de linha continuam no mesmo campo.
            saida.write('"');
            saida.write(campos[i].replace("\"", "\"\""));
            saida.write('"');
        }
        saida.newLine();
    }
}
````

<a id="rastreio-b"></a>

### Rastreabilidade ao fim da etapa B

Ao recarregar a base, o cadastro, as notas, as chamadas e o número reservado para a próxima matrícula são recuperados. O CSV aceita nomes com acentos e aspas.

| Nº | Requisito | Estado | Classe e método ou trabalho previsto |
|---|---|---|---|
| 1 | Herança | Atendido | Aluno e Professor estendem Pessoa. |
| 2 | Classe e método abstratos | Atendido | Pessoa e Pessoa.getPapel(). |
| 3 | Sobrescrita | Atendido | Aluno.toString(), equals(), hashCode() e getPapel(). Professor.getPapel() também sobrescreve a declaração abstrata. |
| 4 | Sobrecarga de métodos | Atendido | ServicoAlunos.buscarAluno(int), buscarAluno(String) e buscarAluno(String, String). FichaFrequencia.registrarFrequencia(boolean), registrarFrequencia(boolean, LocalDate) e registrarFrequencia(boolean, LocalDate, String). |
| 5 | Construtores | Atendido | Professor(), Professor(String) e Professor(String, String). Aluno(String) e Aluno(String, String). |
| 6 | Encapsulamento e validação | Atendido | Pessoa.setNome(), Boletim.setNota() e FichaFrequencia.setPercentual(). A matrícula é final e o percentual é atualizado dentro da ficha. |
| 7 | Atributo de classe | Atendido | Aluno.proximaMatricula e Aluno(String, String). DadosAcademicos.guardar() conserva a próxima matrícula e restaurarContador() retoma a sequência. |
| 8 | Polimorfismo | Parcial | A lista de Pessoa e as duas implementações de getPapel() já existem. A chamada por uma referência Pessoa aparecerá em TelaPrincipal.mostrarParticipantes() na etapa C. |
| 9 | Vetor e coleções | Atendido | Boletim.notas é um vetor. DadosAcademicos.guardar()/consultar() usam HashMap&lt;Integer, Aluno&gt;. FichaFrequencia.getRegistros() devolve um ArrayList. |
| 10 | Interface gráfica Swing | Previsto para C | A etapa C acrescenta JFrame, JTable, menus, os formulários e JOptionPane. |
| 11 | Exceções personalizadas e tratamento | Parcial | As exceções de domínio já existem. ArquivoDados.carregar()/salvar() e ExportadorCsv.exportar() tratam erros de arquivo. A interface exibirá os erros na etapa C. |
| 12 | Manipulação de arquivos | Parcial | ArquivoDados.carregar()/salvar() e ExportadorCsv.exportar() já funcionam. SessaoAcademica.confirmar() chama o gravador. A abertura automática em gui.Main e a ação de exportar entram em C. |
| 13 | Interface Java — extra | Atendido | Boletim implements Calculavel implementa calcularMedia(). ArquivoDados implementa o contrato adicional GravadorDados.salvar(). |

<a id="etapa-c"></a>

## Etapa C · Interface gráfica Swing

Acrescente estas telas às etapas A e B. Execute gui.Main para usar o aplicativo. Na aba Frequência, uma alteração percorre o painel, o serviço, a ficha e a gravação antes de atualizar a tela de relatório.

### `src/gui/TelaUtil.java`

Agrupa apenas elementos usados por mais de uma tela, como tabelas, campos com rótulos e mensagens.

````java
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Aluno;

final class TelaUtil {
    private TelaUtil() {
    }

    static JPanel titulo(String texto, String orientacao) {
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        JLabel titulo = new JLabel(texto);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(new JLabel(orientacao), BorderLayout.CENTER);
        return painel;
    }

    static void margem(JPanel painel) {
        painel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    static JPanel formulario() {
        return new JPanel(new GridBagLayout());
    }

    static void campo(JPanel painel, int linha, String texto, JComponent entrada) {
        GridBagConstraints posicao = new GridBagConstraints();
        posicao.gridy = linha;
        posicao.gridx = 0;
        posicao.anchor = GridBagConstraints.LINE_START;
        posicao.insets = new Insets(3, 0, 3, 8);
        JLabel rotulo = new JLabel(texto);
        rotulo.setLabelFor(entrada);
        painel.add(rotulo, posicao);
        posicao.gridx = 1;
        posicao.weightx = 1;
        posicao.fill = GridBagConstraints.HORIZONTAL;
        painel.add(entrada, posicao);
    }

    static JPanel barra(Component... itens) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 4));
        for (Component item : itens) {
            painel.add(item);
        }
        return painel;
    }

    static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    static JTable tabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(25);
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        return tabela;
    }

    static void preencherAlunos(JComboBox<Aluno> caixa, List<Aluno> alunos) {
        Aluno anterior = (Aluno) caixa.getSelectedItem();
        DefaultComboBoxModel<Aluno> modelo = new DefaultComboBoxModel<>();
        for (Aluno aluno : alunos) {
            modelo.addElement(aluno);
        }
        caixa.setModel(modelo);
        int indice = modelo.getIndexOf(anterior);
        if (indice >= 0) {
            caixa.setSelectedIndex(indice);
        }
    }

    static JLabel mensagem() {
        JLabel mensagem = new JLabel(" ");
        mensagem.setForeground(new Color(17, 83, 72));
        return mensagem;
    }

    static void avisar(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "MyClass", JOptionPane.WARNING_MESSAGE);
    }
}
````

### `src/gui/PainelAlunos.java`

A seleção da tabela coloca o formulário em edição. Novo aluno prepara o formulário para cadastro.

````java
package gui;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import excecao.AlunoNaoEncontradoException;
import modelo.Aluno;
import servico.ServicoAlunos;

public final class PainelAlunos extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ServicoAlunos servico;
    private final Runnable aoAlterar;
    private final JComboBox<String> modo = new JComboBox<>(new String[]{"Nome", "Nome e turma", "Matrícula"});
    private final JTextField termo = new JTextField(13);
    private final JTextField turmaBusca = new JTextField(9);
    private final DefaultTableModel modelo = TelaUtil.modelo("Matrícula", "Nome", "Turma");
    private final JTable tabela = TelaUtil.tabela(modelo);
    private final JTextField nome = new JTextField(18);
    private final JTextField turma = new JTextField(11);
    private final JButton salvar = new JButton("Cadastrar");
    private final JButton excluir = new JButton("Excluir");
    private final JLabel mensagem = TelaUtil.mensagem();
    private Integer matriculaEmEdicao;

    public PainelAlunos(ServicoAlunos servico, Runnable aoAlterar) {
        super(new BorderLayout(0, 10));
        this.servico = servico;
        this.aoAlterar = aoAlterar;
        TelaUtil.margem(this);
        JButton buscar = new JButton("Buscar");
        JButton listar = new JButton("Listar todos");
        JButton novo = new JButton("Novo aluno");
        JPanel topo = new JPanel(new BorderLayout(0, 6));
        topo.add(TelaUtil.titulo("Cadastro de alunos", "Selecione um aluno para editar ou use Novo aluno para cadastrar."), BorderLayout.NORTH);
        topo.add(TelaUtil.barra(new JLabel("Buscar por"), modo, termo, new JLabel("Turma"), turmaBusca,
                buscar, listar), BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel editor = new JPanel(new BorderLayout());
        JPanel campos = TelaUtil.formulario();
        TelaUtil.campo(campos, 0, "Nome do aluno", nome);
        TelaUtil.campo(campos, 1, "Turma do aluno", turma);
        editor.add(campos, BorderLayout.NORTH);
        editor.add(TelaUtil.barra(novo, salvar, excluir), BorderLayout.CENTER);
        editor.add(mensagem, BorderLayout.SOUTH);
        add(editor, BorderLayout.SOUTH);

        modo.addActionListener(e -> ajustarFiltro());
        buscar.addActionListener(e -> buscar());
        termo.addActionListener(e -> buscar());
        turmaBusca.addActionListener(e -> buscar());
        listar.addActionListener(e -> listarTodos());
        novo.addActionListener(e -> novoAluno());
        salvar.addActionListener(e -> salvar());
        excluir.addActionListener(e -> excluir());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                editarSelecao();
            }
        });
        ajustarFiltro();
        listarTodos();
    }

    private void ajustarFiltro() {
        turmaBusca.setEnabled(modo.getSelectedIndex() == 1);
        termo.setToolTipText(modo.getSelectedIndex() == 2 ? "Número da matrícula" : "Nome completo ou parte do nome");
    }

    private void novoAluno() {
        tabela.clearSelection();
        matriculaEmEdicao = null;
        nome.setText("");
        turma.setText(Aluno.TURMA_PADRAO);
        salvar.setText("Cadastrar");
        excluir.setEnabled(false);
        mensagem.setText("Informe o nome e a turma para cadastrar.");
        nome.requestFocusInWindow();
    }

    private void editarSelecao() {
        int linha = tabela.getSelectedRow();
        matriculaEmEdicao = (Integer) modelo.getValueAt(linha, 0);
        nome.setText((String) modelo.getValueAt(linha, 1));
        turma.setText((String) modelo.getValueAt(linha, 2));
        salvar.setText("Salvar edição");
        excluir.setEnabled(true);
        mensagem.setText("Editando matrícula " + matriculaEmEdicao + ".");
    }

    private void mostrar(List<Aluno> alunos) {
        modelo.setRowCount(0);
        for (Aluno aluno : alunos) {
            modelo.addRow(new Object[]{aluno.getMatricula(), aluno.getNome(), aluno.getTurma()});
        }
        novoAluno();
        mensagem.setText("Alunos encontrados: " + alunos.size());
    }

    private void listarTodos() {
        termo.setText("");
        turmaBusca.setText("");
        mostrar(servico.listarAlunos());
    }

    private void buscar() {
        try {
            String texto = termo.getText().trim();
            if (modo.getSelectedIndex() == 2) {
                ArrayList<Aluno> encontrado = new ArrayList<>();
                encontrado.add(servico.buscarAluno(Integer.parseInt(texto)));
                mostrar(encontrado);
            } else if (modo.getSelectedIndex() == 1) {
                mostrar(servico.buscarAluno(texto, turmaBusca.getText()));
            } else {
                mostrar(servico.buscarAluno(texto));
            }
        } catch (NumberFormatException e) {
            TelaUtil.avisar(this, "Digite uma matrícula numérica.");
        } catch (AlunoNaoEncontradoException e) {
            mostrar(new ArrayList<Aluno>());
            TelaUtil.avisar(this, e.getMessage());
        } catch (IllegalArgumentException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }

    private void salvar() {
        try {
            int matricula;
            String retorno;
            if (matriculaEmEdicao == null) {
                matricula = servico.cadastrar(nome.getText(), turma.getText()).getMatricula();
                retorno = "Aluno cadastrado. Matrícula " + matricula + ".";
            } else {
                matricula = matriculaEmEdicao;
                servico.editar(matricula, nome.getText(), turma.getText());
                retorno = "Cadastro atualizado.";
            }
            listarTodos();
            for (int linha = 0; linha < modelo.getRowCount(); linha++) {
                if ((Integer) modelo.getValueAt(linha, 0) == matricula) {
                    tabela.setRowSelectionInterval(linha, linha);
                    break;
                }
            }
            aoAlterar.run();
            mensagem.setText(retorno);
        } catch (IOException | AlunoNaoEncontradoException | IllegalArgumentException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }

    private void excluir() {
        if (matriculaEmEdicao == null) {
            return;
        }
        String pergunta = "Excluir a matrícula " + matriculaEmEdicao + " e todas as suas notas e chamadas?";
        int escolha = JOptionPane.showConfirmDialog(this, pergunta, "Excluir aluno",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (escolha == JOptionPane.YES_OPTION) {
            try {
                servico.excluir(matriculaEmEdicao);
                listarTodos();
                aoAlterar.run();
                mensagem.setText("Aluno excluído.");
            } catch (IOException | AlunoNaoEncontradoException e) {
                TelaUtil.avisar(this, e.getMessage());
            }
        }
    }
}
````

### `src/gui/PainelNotas.java`

Converte os campos digitados, chama o serviço e mostra a média atualizada.

````java
package gui;

import java.awt.BorderLayout;
import java.io.IOException;
import javax.swing.*;
import excecao.AlunoNaoEncontradoException;
import excecao.NotaInvalidaException;
import modelo.Aluno;
import modelo.Boletim;
import servico.RelatorioAcademico;
import servico.ServicoAlunos;
import servico.ServicoNotas;

public final class PainelNotas extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ServicoAlunos alunos;
    private final ServicoNotas notas;
    private final Runnable aoAlterar;
    private final JComboBox<Aluno> selecao = new JComboBox<>();
    private final JTextField[] campos = new JTextField[Boletim.QUANTIDADE_AVALIACOES];
    private final JButton salvar = new JButton("Salvar notas");
    private final JLabel media = new JLabel();
    private final JLabel mensagem = TelaUtil.mensagem();

    public PainelNotas(ServicoAlunos alunos, ServicoNotas notas, Runnable aoAlterar) {
        super(new BorderLayout(0, 12));
        this.alunos = alunos;
        this.notas = notas;
        this.aoAlterar = aoAlterar;
        TelaUtil.margem(this);
        add(TelaUtil.titulo("Notas e média", "Use notas de 0 a 10. Deixe o campo vazio para manter a avaliação pendente."), BorderLayout.NORTH);
        JPanel formulario = TelaUtil.formulario();
        TelaUtil.campo(formulario, 0, "Aluno", selecao);
        for (int i = 0; i < campos.length; i++) {
            campos[i] = new JTextField(10);
            TelaUtil.campo(formulario, i + 1, "AV" + (i + 1), campos[i]);
        }
        TelaUtil.campo(formulario, campos.length + 1, "Média", media);
        JPanel area = new JPanel(new BorderLayout(0, 8));
        area.add(formulario, BorderLayout.NORTH);
        area.add(TelaUtil.barra(salvar), BorderLayout.CENTER);
        area.add(mensagem, BorderLayout.SOUTH);
        JPanel corpo = new JPanel(new BorderLayout());
        corpo.add(area, BorderLayout.NORTH);
        add(corpo, BorderLayout.CENTER);

        selecao.addActionListener(e -> carregarSelecao());
        salvar.addActionListener(e -> salvar());
        atualizarAlunos();
    }

    public void atualizarAlunos() {
        TelaUtil.preencherAlunos(selecao, alunos.listarAlunos());
        carregarSelecao();
    }

    private void carregarSelecao() {
        Aluno aluno = (Aluno) selecao.getSelectedItem();
        for (int i = 0; i < campos.length; i++) {
            Double nota = aluno == null ? null : aluno.getBoletim().getNota(i + 1);
            campos[i].setText(nota == null ? "" : RelatorioAcademico.formatarNota(nota));
            campos[i].setEnabled(aluno != null);
        }
        Double valor = aluno == null ? null : aluno.getBoletim().calcularMedia();
        media.setText(RelatorioAcademico.formatarMedia(valor));
        salvar.setEnabled(aluno != null);
        mensagem.setText(aluno == null ? "Cadastre um aluno para lançar notas." : " ");
    }

    private Double lerNota(int indice) {
        String texto = campos[indice].getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return Double.valueOf(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Digite um número na AV" + (indice + 1) + ".");
        }
    }

    private void salvar() {
        Aluno aluno = (Aluno) selecao.getSelectedItem();
        if (aluno == null) {
            return;
        }
        try {
            notas.salvarNotas(aluno.getMatricula(), lerNota(0), lerNota(1), lerNota(2));
            atualizarAlunos();
            aoAlterar.run();
            mensagem.setText("Notas salvas. Média atualizada.");
        } catch (NotaInvalidaException e) {
            TelaUtil.avisar(this, e.getMessage());
        } catch (IOException | AlunoNaoEncontradoException | IllegalArgumentException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }
}
````

### `src/gui/PainelFrequencia.java`

A seleção de uma linha recupera a data e o registro. Ao salvar, a ficha resolve se é uma nova aula ou uma correção.

````java
package gui;

import java.awt.BorderLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import excecao.AlunoNaoEncontradoException;
import modelo.Aluno;
import modelo.RegistroFrequencia;
import servico.RelatorioAcademico;
import servico.ServicoAlunos;
import servico.ServicoFrequencia;

public final class PainelFrequencia extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final ServicoAlunos alunos;
    private final ServicoFrequencia frequencia;
    private final Runnable aoAlterar;
    private final JComboBox<Aluno> selecao = new JComboBox<>();
    private final JTextField data = new JTextField(12);
    private final JComboBox<String> marcacao = new JComboBox<>(new String[]{"Presença", "Falta"});
    private final JTextField justificativa = new JTextField(20);
    private final JLabel percentual = new JLabel();
    private final JLabel mensagem = TelaUtil.mensagem();
    private final JButton salvar = new JButton("Salvar chamada");
    private final DefaultTableModel modelo = TelaUtil.modelo("Data", "Registro", "Justificativa");
    private final JTable tabela = TelaUtil.tabela(modelo);
    private ArrayList<RegistroFrequencia> historico = new ArrayList<>();

    public PainelFrequencia(ServicoAlunos alunos, ServicoFrequencia frequencia, Runnable aoAlterar) {
        super(new BorderLayout(0, 10));
        this.alunos = alunos;
        this.frequencia = frequencia;
        this.aoAlterar = aoAlterar;
        TelaUtil.margem(this);
        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.add(TelaUtil.titulo("Chamada por aluno", "Use uma nova data para registrar uma aula. Selecione uma linha do histórico para corrigi-la."), BorderLayout.NORTH);
        JPanel formulario = TelaUtil.formulario();
        TelaUtil.campo(formulario, 0, "Aluno", selecao);
        TelaUtil.campo(formulario, 1, "Data (dd/mm/aaaa)", data);
        TelaUtil.campo(formulario, 2, "Registro", marcacao);
        TelaUtil.campo(formulario, 3, "Justificativa", justificativa);
        TelaUtil.campo(formulario, 4, "Frequência", percentual);
        topo.add(formulario, BorderLayout.CENTER);
        JButton novo = new JButton("Nova chamada");
        topo.add(TelaUtil.barra(novo, salvar), BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(mensagem, BorderLayout.SOUTH);

        selecao.addActionListener(e -> carregarSelecao());
        novo.addActionListener(e -> novaChamada());
        salvar.addActionListener(e -> salvar());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                RegistroFrequencia registro = historico.get(linha);
                data.setText(DATA.format(registro.getData()));
                marcacao.setSelectedIndex(registro.isPresente() ? 0 : 1);
                justificativa.setText(registro.getJustificativa());
                mensagem.setText("Editando a chamada de " + data.getText() + ".");
            }
        });
        atualizarAlunos();
    }

    public void atualizarAlunos() {
        TelaUtil.preencherAlunos(selecao, alunos.listarAlunos());
        carregarSelecao();
    }

    private void carregarSelecao() {
        Aluno aluno = (Aluno) selecao.getSelectedItem();
        tabela.clearSelection();
        modelo.setRowCount(0);
        historico = aluno == null ? new ArrayList<RegistroFrequencia>() : aluno.getFichaFrequencia().getRegistros();
        for (RegistroFrequencia registro : historico) {
            modelo.addRow(new Object[]{DATA.format(registro.getData()),
                    registro.isPresente() ? "Presença" : "Falta", registro.getJustificativa()});
        }
        Double valor = aluno == null ? null : aluno.getFichaFrequencia().getPercentual();
        percentual.setText(RelatorioAcademico.formatarFrequencia(valor));
        salvar.setEnabled(aluno != null);
        novaChamada();
    }

    private void novaChamada() {
        tabela.clearSelection();
        data.setText("");
        marcacao.setSelectedIndex(0);
        justificativa.setText("");
        mensagem.setText(selecao.getSelectedItem() == null ? "Cadastre um aluno para registrar a chamada."
                : "Data em branco usa o dia de hoje. A justificativa é opcional.");
    }

    private void salvar() {
        Aluno aluno = (Aluno) selecao.getSelectedItem();
        if (aluno == null) {
            return;
        }
        try {
            boolean presente = marcacao.getSelectedIndex() == 0;
            String texto = data.getText().trim();
            String motivo = justificativa.getText().trim();
            int matricula = aluno.getMatricula();
            if (texto.isEmpty() && motivo.isEmpty()) {
                frequencia.registrarFrequencia(matricula, presente);
            } else {
                LocalDate dia = texto.isEmpty() ? LocalDate.now() : LocalDate.parse(texto, DATA);
                if (motivo.isEmpty()) {
                    frequencia.registrarFrequencia(matricula, presente, dia);
                } else {
                    frequencia.registrarFrequencia(matricula, presente, dia, motivo);
                }
            }
            atualizarAlunos();
            aoAlterar.run();
            mensagem.setText("Chamada salva. Frequência atualizada.");
        } catch (DateTimeParseException e) {
            TelaUtil.avisar(this, "Informe uma data válida no formato dd/mm/aaaa.");
        } catch (IOException | AlunoNaoEncontradoException | IllegalArgumentException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }
}
````

### `src/gui/PainelRelatorio.java`

Exibe as linhas do relatório e exporta aquela mesma lista através de um seletor de arquivos.

````java
package gui;

import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import persistencia.ExportadorCsv;
import servico.RelatorioAcademico;
import servico.ServicoAlunos;

public final class PainelRelatorio extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ServicoAlunos alunos;
    private final DefaultTableModel modelo = TelaUtil.modelo(RelatorioAcademico.colunas());
    private final JLabel mensagem = TelaUtil.mensagem();
    private ArrayList<String[]> linhas = new ArrayList<>();

    public PainelRelatorio(ServicoAlunos alunos) {
        super(new BorderLayout(0, 10));
        this.alunos = alunos;
        TelaUtil.margem(this);
        add(TelaUtil.titulo("Relatório da turma", "O traço indica um dado pendente. A situação usa a média antes do arredondamento para exibição."), BorderLayout.NORTH);
        JTable tabela = TelaUtil.tabela(modelo);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(8).setPreferredWidth(125);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        JButton exportar = new JButton("Exportar CSV");
        exportar.addActionListener(e -> escolherDestino());
        add(TelaUtil.barra(exportar, mensagem), BorderLayout.SOUTH);
        atualizar();
    }

    public void atualizar() {
        linhas = RelatorioAcademico.linhas(alunos.listarAlunos());
        modelo.setRowCount(0);
        for (String[] linha : linhas) {
            modelo.addRow(linha);
        }
        mensagem.setText("Alunos no relatório: " + linhas.size());
    }

    public void exportarPara(Path destino) throws IOException {
        ExportadorCsv.exportar(destino, RelatorioAcademico.colunas(), linhas);
    }

    public void escolherDestino() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Exportar relatório da turma");
        seletor.setFileFilter(new FileNameExtensionFilter("Relatório CSV (*.csv)", "csv"));
        seletor.setSelectedFile(new File("relatorio-myclass.csv"));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destino = seletor.getSelectedFile().toPath().toAbsolutePath();
        String nome = destino.getFileName().toString();
        if (!nome.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            destino = destino.resolveSibling(nome + ".csv");
        }
        if (Files.exists(destino)) {
            int escolha = JOptionPane.showConfirmDialog(this, "Substituir " + destino.getFileName() + "?",
                    "Exportar CSV", JOptionPane.YES_NO_OPTION);
            if (escolha != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            exportarPara(destino);
            mensagem.setText("Relatório exportado.");
            JOptionPane.showMessageDialog(this, "Relatório salvo em " + destino);
        } catch (IOException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }
}
````

### `src/gui/TelaPrincipal.java`

Conecta os módulos em um JFrame com abas e menus. A consulta de participantes usa polimorfismo.

````java
package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Pessoa;
import modelo.Professor;
import persistencia.ArquivoDados;
import servico.ServicoAlunos;
import servico.ServicoFrequencia;
import servico.ServicoNotas;
import servico.SessaoAcademica;

public final class TelaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;
    private final ArquivoDados arquivo;
    private final ServicoAlunos alunos;
    private final PainelNotas painelNotas;
    private final PainelFrequencia painelFrequencia;
    private final PainelRelatorio relatorio;
    private final JTabbedPane abas = new JTabbedPane();

    public TelaPrincipal(SessaoAcademica sessao, ArquivoDados arquivo) {
        super("MyClass · Diário de classe");
        this.arquivo = arquivo;
        alunos = new ServicoAlunos(sessao);
        relatorio = new PainelRelatorio(alunos);
        painelNotas = new PainelNotas(alunos, new ServicoNotas(sessao), relatorio::atualizar);
        painelFrequencia = new PainelFrequencia(alunos, new ServicoFrequencia(sessao), relatorio::atualizar);
        abas.addTab("Alunos", new PainelAlunos(alunos, this::atualizarCadastro));
        abas.addTab("Notas", painelNotas);
        abas.addTab("Frequência", painelFrequencia);
        abas.addTab("Relatório", relatorio);
        add(cabecalho(sessao.getProfessor()), BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
        JLabel rodape = new JLabel("Cadastro local  ·  " + arquivo.getCaminho());
        rodape.setBorder(BorderFactory.createEmptyBorder(5, 16, 7, 16));
        add(rodape, BorderLayout.SOUTH);
        setJMenuBar(menu());
        setMinimumSize(new Dimension(780, 580));
        setSize(1000, 670);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                encerrar();
            }
        });
    }

    private JPanel cabecalho(Professor professor) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        painel.setBackground(new Color(27, 66, 75));
        JLabel marca = new JLabel("MyClass");
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 23f));
        marca.setForeground(Color.WHITE);
        JLabel disciplina = new JLabel(professor.getNome() + "  ·  " + professor.getDisciplina());
        disciplina.setForeground(Color.WHITE);
        painel.add(marca, BorderLayout.WEST);
        painel.add(disciplina, BorderLayout.EAST);
        return painel;
    }

    private JMenuBar menu() {
        JMenuBar barra = new JMenuBar();
        JMenu arquivoMenu = new JMenu("Arquivo");
        JMenuItem exportar = new JMenuItem("Exportar relatório CSV");
        JMenuItem sair = new JMenuItem("Sair");
        exportar.addActionListener(e -> {
            abas.setSelectedComponent(relatorio);
            relatorio.escolherDestino();
        });
        sair.addActionListener(e -> encerrar());
        arquivoMenu.add(exportar);
        arquivoMenu.addSeparator();
        arquivoMenu.add(sair);
        JMenu consulta = new JMenu("Consulta");
        JMenuItem participantes = new JMenuItem("Participantes");
        participantes.addActionListener(e -> mostrarParticipantes());
        consulta.add(participantes);
        barra.add(arquivoMenu);
        barra.add(consulta);
        return barra;
    }

    private void mostrarParticipantes() {
        DefaultTableModel modelo = TelaUtil.modelo("Nome", "Papel");
        // Polimorfismo: o Java escolhe getPapel() pelo tipo real de cada objeto.
        for (Pessoa pessoa : alunos.listarParticipantes()) {
            modelo.addRow(new Object[]{pessoa.getNome(), pessoa.getPapel()});
        }
        JScrollPane rolagem = new JScrollPane(TelaUtil.tabela(modelo));
        rolagem.setPreferredSize(new Dimension(400, 220));
        JOptionPane.showMessageDialog(this, rolagem, "Participantes", JOptionPane.PLAIN_MESSAGE);
    }

    private void atualizarCadastro() {
        painelNotas.atualizarAlunos();
        painelFrequencia.atualizarAlunos();
        relatorio.atualizar();
    }

    private void encerrar() {
        try {
            arquivo.close();
            dispose();
        } catch (IOException e) {
            TelaUtil.avisar(this, "Falha ao fechar o cadastro. " + e.getMessage());
        }
    }
}
````

### `src/gui/Main.java`

Abre o cadastro local e cria a janela na thread de eventos do Swing.

````java
package gui;

import java.awt.EventQueue;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
import modelo.DadosAcademicos;
import persistencia.ArquivoDados;
import servico.SessaoAcademica;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            Path caminho = Paths.get(System.getProperty("user.home"), "MyClass", "myclass.ser");
            try {
                ArquivoDados arquivo = new ArquivoDados(caminho);
                try {
                    DadosAcademicos dados = arquivo.carregar();
                    SessaoAcademica sessao = new SessaoAcademica(dados, arquivo);
                    new TelaPrincipal(sessao, arquivo).setVisible(true);
                } catch (IOException | RuntimeException e) {
                    arquivo.close();
                    throw e;
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Falha ao abrir MyClass",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
````

<a id="rastreio-c"></a>

### Rastreabilidade ao fim da etapa C

Na interface, o cadastro alimenta as abas de notas, frequência e relatório. Em Consulta → Participantes, a chamada a getPapel() passa por objetos dos dois tipos.

| Nº | Requisito | Estado | Classe e método ou trabalho previsto |
|---|---|---|---|
| 1 | Herança | Atendido | Aluno e Professor estendem Pessoa. |
| 2 | Classe e método abstratos | Atendido | Pessoa e Pessoa.getPapel(). |
| 3 | Sobrescrita | Atendido | Aluno.toString(), equals(), hashCode() e getPapel(). Professor.getPapel() também sobrescreve a declaração abstrata. |
| 4 | Sobrecarga de métodos | Atendido | ServicoAlunos.buscarAluno(int), buscarAluno(String) e buscarAluno(String, String). FichaFrequencia.registrarFrequencia(boolean), registrarFrequencia(boolean, LocalDate) e registrarFrequencia(boolean, LocalDate, String). |
| 5 | Construtores | Atendido | Professor(), Professor(String) e Professor(String, String). Aluno(String) e Aluno(String, String). |
| 6 | Encapsulamento e validação | Atendido | Pessoa.setNome(), Boletim.setNota() e FichaFrequencia.setPercentual(). A matrícula é final e o percentual é atualizado dentro da ficha. |
| 7 | Atributo de classe | Atendido | Aluno.proximaMatricula e Aluno(String, String). DadosAcademicos.guardar() conserva a próxima matrícula e restaurarContador() retoma a sequência. |
| 8 | Polimorfismo | Atendido | ServicoAlunos.listarParticipantes() devolve ArrayList&lt;Pessoa&gt;. TelaPrincipal.mostrarParticipantes() chama pessoa.getPapel() para professor e alunos. |
| 9 | Vetor e coleções | Atendido | Boletim.notas é um vetor. DadosAcademicos.guardar()/consultar() usam HashMap&lt;Integer, Aluno&gt;. FichaFrequencia.getRegistros() devolve um ArrayList. |
| 10 | Interface gráfica Swing | Atendido | Main.main(), TelaPrincipal e seu menu(), TelaUtil.tabela()/avisar(), os quatro painéis e seus botões de ação. |
| 11 | Exceções personalizadas e tratamento | Atendido | SessaoAcademica.buscar() e Boletim.setNota() lançam as exceções. ArquivoDados.carregar()/salvar() tratam E/S. PainelAlunos.buscar() e PainelNotas.salvar() apresentam as mensagens. |
| 12 | Manipulação de arquivos | Atendido | ArquivoDados.carregar()/salvar(), Main.main() na abertura e SessaoAcademica.confirmar() em cada alteração. PainelRelatorio.exportarPara() chama ExportadorCsv.exportar(). |
| 13 | Interface Java — extra | Atendido | Boletim implements Calculavel implementa calcularMedia(). ArquivoDados implementa o contrato adicional GravadorDados.salvar(). |

<a id="etapa-d"></a>

## Etapa D · Integração e testes

Acrescente as duas classes de teste. Execute teste.TestesMyClass e teste.TestesSwing como aplicações Java. As pastas temporárias isolam os testes do cadastro real do professor. O README acompanha o projeto final.

### `src/teste/TestesMyClass.java`

Exercita regras, buscas, limites, falhas de escrita, reabertura da base e exportação. Usa a biblioteca padrão.

````java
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
````

### `src/teste/TestesSwing.java`

Aciona os componentes reais e compara o relatório visível com o CSV. Os testes funcionam inclusive em modo gráfico desativado.

````java
package teste;

import java.awt.Component;
import java.awt.Container;
import java.awt.EventQueue;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import gui.PainelAlunos;
import gui.PainelFrequencia;
import gui.PainelNotas;
import gui.PainelRelatorio;
import persistencia.ArquivoDados;
import servico.*;

public final class TestesSwing {
    private static int verificacoes;

    private TestesSwing() {
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("myclass-swing-");
        try (ArquivoDados arquivo = new ArquivoDados(pasta.resolve("myclass.ser"))) {
            SessaoAcademica sessao = new SessaoAcademica(arquivo.carregar(), arquivo);
            EventQueue.invokeAndWait(() -> {
                try {
                    testarPaineis(sessao, pasta);
                } catch (IOException e) {
                    throw new AssertionError(e);
                }
            });
            System.out.println("Painéis Swing: " + verificacoes + " verificações passaram.");
        } finally {
            TestesMyClass.limparPastaDeTeste(pasta);
        }
    }

    private static void testarPaineis(SessaoAcademica sessao, Path pasta) throws IOException {
        ServicoAlunos alunos = new ServicoAlunos(sessao);
        PainelRelatorio relatorio = new PainelRelatorio(alunos);
        PainelNotas notas = new PainelNotas(alunos, new ServicoNotas(sessao), relatorio::atualizar);
        PainelFrequencia chamada = new PainelFrequencia(alunos, new ServicoFrequencia(sessao), relatorio::atualizar);
        PainelAlunos cadastro = new PainelAlunos(alunos, () -> {
            notas.atualizarAlunos();
            chamada.atualizarAlunos();
            relatorio.atualizar();
        });
        verificar(!botao(notas, "Salvar notas").isEnabled(), "Notas desabilitadas sem aluno");
        verificar(!botao(chamada, "Salvar chamada").isEnabled(), "Chamada desabilitada sem aluno");
        campo(cadastro, "Nome do aluno").setText("João");
        botao(cadastro, "Cadastrar").doClick();
        verificar(tabela(cadastro).getRowCount() == 1 && tabela(relatorio).getRowCount() == 1,
                "Cadastro atualiza o relatório");
        campo(cadastro, "Nome do aluno").setText("João Lima");
        botao(cadastro, "Salvar edição").doClick();
        verificar(tabela(relatorio).getValueAt(0, 1).equals("João Lima"), "Edição pela seleção");

        campo(notas, "AV1").setText("8");
        campo(notas, "AV2").setText("6,0");
        campo(notas, "AV3").setText("7");
        botao(notas, "Salvar notas").doClick();
        verificar(tabela(relatorio).getValueAt(0, 6).equals("7,00"), "Média calculada na tela");
        verificar(tabela(relatorio).getValueAt(0, 8).equals("Em andamento"), "Sem chamadas");
        registrar(chamada, "03/11/2026", true);
        registrar(chamada, "04/11/2026", true);
        registrar(chamada, "05/11/2026", false);
        registrar(chamada, "06/11/2026", false);
        verificar(tabela(relatorio).getValueAt(0, 7).equals("50,00%"), "Duas presenças em quatro");
        verificar(tabela(relatorio).getValueAt(0, 8).equals("Reprovado"), "Situação com 50%");
        tabela(chamada).setRowSelectionInterval(2, 2);
        verificar(campo(chamada, "Data (dd/mm/aaaa)").getText().equals("05/11/2026"),
                "Selecionar histórico recupera a data");
        ((JComboBox<?>) entrada(chamada, "Registro")).setSelectedIndex(0);
        botao(chamada, "Salvar chamada").doClick();
        verificar(tabela(chamada).getRowCount() == 4, "Correção não duplica linha");
        verificar(tabela(relatorio).getValueAt(0, 7).equals("75,00%")
                && tabela(relatorio).getValueAt(0, 8).equals("Aprovado"), "Correção muda a situação");

        Path destino = pasta.resolve("relatorio.csv");
        relatorio.exportarPara(destino);
        List<String> csv = Files.readAllLines(destino, StandardCharsets.UTF_8);
        JTable tela = tabela(relatorio);
        String[] valores = new String[tela.getColumnCount()];
        for (int i = 0; i < valores.length; i++) {
            valores[i] = tela.getValueAt(0, i).toString();
        }
        verificar(csv.size() == 2 && csv.get(1).equals("\"" + String.join("\";\"", valores) + "\""),
                "Linha exportada corresponde a cada célula visível");
        campo(notas, "AV1").setText("");
        botao(notas, "Salvar notas").doClick();
        verificar(tela.getValueAt(0, 6).equals("—") && tela.getValueAt(0, 8).equals("Em andamento"),
                "Remover a AV1 deixa a média pendente");
    }

    private static void registrar(PainelFrequencia painel, String data, boolean presente) {
        campo(painel, "Data (dd/mm/aaaa)").setText(data);
        ((JComboBox<?>) entrada(painel, "Registro")).setSelectedIndex(presente ? 0 : 1);
        botao(painel, "Salvar chamada").doClick();
    }

    // Os testes usam os rótulos e os botões reais do Swing na thread de eventos.
    private static ArrayList<Component> componentes(Container pai) {
        ArrayList<Component> lista = new ArrayList<>();
        for (Component item : pai.getComponents()) {
            lista.add(item);
            if (item instanceof Container) {
                lista.addAll(componentes((Container) item));
            }
        }
        return lista;
    }

    private static Component entrada(Container painel, String texto) {
        for (Component item : componentes(painel)) {
            if (item instanceof JLabel && texto.equals(((JLabel) item).getText())) {
                return ((JLabel) item).getLabelFor();
            }
        }
        throw new AssertionError("Rótulo ausente: " + texto);
    }

    private static JTextField campo(Container painel, String texto) {
        return (JTextField) entrada(painel, texto);
    }

    private static JButton botao(Container painel, String texto) {
        for (Component item : componentes(painel)) {
            if (item instanceof JButton && texto.equals(((JButton) item).getText())) {
                return (JButton) item;
            }
        }
        throw new AssertionError("Botão ausente: " + texto);
    }

    private static JTable tabela(Container painel) {
        for (Component item : componentes(painel)) {
            if (item instanceof JTable) {
                return (JTable) item;
            }
        }
        throw new AssertionError("Tabela ausente");
    }

    private static void verificar(boolean condicao, String caso) {
        if (!condicao) {
            throw new AssertionError(caso);
        }
        verificacoes++;
    }
}
````

### `README.md`

Instruções incluídas na raiz do projeto para importar, executar e repetir os testes no Eclipse.

````markdown
# MyClass

Diário de classe para um professor. Projeto Java do Eclipse com Swing, configuração de código-fonte Java 8 e codificação UTF-8. O cadastro inicia vazio.

## Importar e executar

1. Abra o Eclipse IDE com suporte a Java e um JDK configurado no ambiente.
2. Em **File → Import… → General → Existing Projects into Workspace**, clique em **Next**.
3. Marque **Select archive file**, escolha **MyClass.zip**, confira se **MyClass** está selecionado e clique em **Finish**. O próprio Eclipse abre o ZIP.
4. No Package Explorer, abra **MyClass → src → gui → Main.java**. Clique com o botão direito em **Main.java → Run As → Java Application**.
5. Na aba **Alunos**, preencha nome e turma e clique em **Cadastrar**. A matrícula aparece na tabela e a seleção fica disponível nas abas **Notas** e **Frequência**.

## Operar o diário

- **Alunos** permite cadastrar, listar, pesquisar, editar e excluir. Selecione uma linha para editar. Use **Novo aluno** para iniciar outro cadastro. A exclusão pede confirmação e inclui as notas e chamadas daquela matrícula.
- **Notas** aceita vírgula ou ponto decimal. Use **Salvar notas** após editar AV1, AV2 e AV3. Um campo vazio indica avaliação pendente. Zero é uma nota válida.
- **Frequência** aceita uma data no formato **dd/mm/aaaa**. Data vazia usa hoje. Selecione uma linha do histórico para corrigir o registro e salve. Uma falta justificada continua sendo falta.
- **Relatório** mostra uma linha por matrícula. **Exportar CSV** grava as mesmas colunas e linhas em UTF-8, com ponto e vírgula como separador. **Consulta → Participantes** exibe o papel de cada pessoa.

## Regras

A média é a soma de AV1, AV2 e AV3 dividida por 3. A frequência é 100 vezes o número de presenças dividido pelo total de datas registradas para aquele aluno. A situação usa os valores antes do arredondamento de exibição.

| Condição | Situação |
|---|---|
| Alguma nota pendente ou nenhuma chamada | Em andamento |
| Com dados completos, a frequência é menor que 75% ou a média é menor que 5 | Reprovado |
| Frequência de pelo menos 75% e média igual ou superior a 5 e inferior a 7 | Em recuperação |
| Frequência de pelo menos 75% e média de pelo menos 7 | Aprovado |

## Arquivos e testes

O professor local tem acesso direto ao diário. O programa carrega o cadastro ao abrir e o salva a cada alteração confirmada. O rodapé da janela mostra o caminho do arquivo **myclass.ser**, dentro de **MyClass** na pasta pessoal do usuário. A trava de uso evita que duas instâncias gravem o mesmo cadastro ao mesmo tempo.

Em **src/teste**, execute **TestesMyClass.java** e **TestesSwing.java** com **Run As → Java Application**. Cada classe imprime no Console o total de verificações aprovadas e usa uma pasta temporária própria. Os testes Swing acionam botões, campos e tabelas na thread de eventos.

## Módulos da equipe

| Módulo | Classes para começar a leitura |
|---|---|
| Alunos e cadastro local | Pessoa, Aluno, DadosAcademicos, ServicoAlunos, ArquivoDados e PainelAlunos |
| Notas e boletim | Calculavel, Boletim, ServicoNotas, PainelNotas e o método Aluno.getSituacao() |
| Frequência e exportação | RegistroFrequencia, FichaFrequencia, ServicoFrequencia, PainelFrequencia, PainelRelatorio e ExportadorCsv |

A janela principal monta os três serviços com a mesma sessão. RelatorioAcademico fornece os valores formatados consumidos pela tela de relatório e pela exportação.
````

<a id="rastreio-d"></a>

### Rastreabilidade ao fim da etapa D

A suíte de modelo, serviços e arquivos e a suíte de painéis Swing foram executadas com sucesso. Reabertura em outra JVM também foi verificada com exclusão prévia da última matrícula.

| Nº | Requisito | Estado | Classe e método ou trabalho previsto |
|---|---|---|---|
| 1 | Herança | Atendido | Aluno e Professor estendem Pessoa. |
| 2 | Classe e método abstratos | Atendido | Pessoa e Pessoa.getPapel(). |
| 3 | Sobrescrita | Atendido | Aluno.toString(), equals(), hashCode() e getPapel(). Professor.getPapel() também sobrescreve a declaração abstrata. |
| 4 | Sobrecarga de métodos | Atendido | ServicoAlunos.buscarAluno(int), buscarAluno(String) e buscarAluno(String, String). FichaFrequencia.registrarFrequencia(boolean), registrarFrequencia(boolean, LocalDate) e registrarFrequencia(boolean, LocalDate, String). |
| 5 | Construtores | Atendido | Professor(), Professor(String) e Professor(String, String). Aluno(String) e Aluno(String, String). |
| 6 | Encapsulamento e validação | Atendido | Pessoa.setNome(), Boletim.setNota() e FichaFrequencia.setPercentual(). A matrícula é final e o percentual é atualizado dentro da ficha. |
| 7 | Atributo de classe | Atendido | Aluno.proximaMatricula e Aluno(String, String). DadosAcademicos.guardar() conserva a próxima matrícula e restaurarContador() retoma a sequência. |
| 8 | Polimorfismo | Atendido | ServicoAlunos.listarParticipantes() devolve ArrayList&lt;Pessoa&gt;. TelaPrincipal.mostrarParticipantes() chama pessoa.getPapel() para professor e alunos. |
| 9 | Vetor e coleções | Atendido | Boletim.notas é um vetor. DadosAcademicos.guardar()/consultar() usam HashMap&lt;Integer, Aluno&gt;. FichaFrequencia.getRegistros() devolve um ArrayList. |
| 10 | Interface gráfica Swing | Atendido | Main.main(), TelaPrincipal e seu menu(), TelaUtil.tabela()/avisar(), os quatro painéis e seus botões de ação. |
| 11 | Exceções personalizadas e tratamento | Atendido | SessaoAcademica.buscar() e Boletim.setNota() lançam as exceções. ArquivoDados.carregar()/salvar() tratam E/S. PainelAlunos.buscar() e PainelNotas.salvar() apresentam as mensagens. |
| 12 | Manipulação de arquivos | Atendido | ArquivoDados.carregar()/salvar(), Main.main() na abertura e SessaoAcademica.confirmar() em cada alteração. PainelRelatorio.exportarPara() chama ExportadorCsv.exportar(). |
| 13 | Interface Java — extra | Atendido | Boletim implements Calculavel implementa calcularMedia(). ArquivoDados implementa o contrato adicional GravadorDados.salvar(). |
