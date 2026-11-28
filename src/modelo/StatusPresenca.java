package modelo;

public enum StatusPresenca {
    PRESENTE("Presente"),
    FALTA("Falta"),
    JUSTIFICADA("Falta justificada");

    private final String rotulo;

    StatusPresenca(String rotulo) {
        this.rotulo = rotulo;
    }

    @Override
    public String toString() {
        return rotulo;
    }
}
