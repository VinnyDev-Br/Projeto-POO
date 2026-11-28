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
