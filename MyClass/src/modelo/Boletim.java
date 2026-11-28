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
