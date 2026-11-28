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
