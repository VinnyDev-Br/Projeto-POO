package modelo;

import java.io.Serializable;

public class RegistroFrequencia implements Serializable, Exportavel {
    private static final long serialVersionUID = 1L;

    private Aluno aluno;
    private Aula aula;
    private StatusPresenca status;

    public RegistroFrequencia(Aluno aluno, Aula aula, StatusPresenca status) {
        this.aluno = aluno;
        this.aula = aula;
        this.status = status;
    }

    public Aluno getAluno() {
        return aluno;
    }

    public Aula getAula() {
        return aula;
    }

    public StatusPresenca getStatus() {
        return status;
    }

    public void setStatus(StatusPresenca status) {
        this.status = status;
    }

    @Override
    public String paraLinhaCSV() {
        return Exportavel.limpar(aula.getTurma().getNome()) + ";" + aula.getDataFormatada() + ";"
                + aluno.getMatricula() + ";" + Exportavel.limpar(aluno.getNome()) + ";" + status;
    }
}
