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
