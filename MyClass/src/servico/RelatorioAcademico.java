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
