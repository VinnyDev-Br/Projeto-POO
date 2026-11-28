package modelo;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Aula implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Turma turma;
    private LocalDate data;
    private String descricao;

    public Aula(Turma turma, LocalDate data, String descricao) {
        this.turma = turma;
        this.data = data;
        setDescricao(descricao);
    }

    public Turma getTurma() {
        return turma;
    }

    public LocalDate getData() {
        return data;
    }

    public String getDataFormatada() {
        return data.format(FMT);
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = (descricao == null) ? "" : descricao.trim();
    }

    @Override
    public String toString() {
        return turma.getNome() + " - " + getDataFormatada();
    }
}
