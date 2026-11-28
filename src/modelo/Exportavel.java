package modelo;

public interface Exportavel {

    String paraLinhaCSV();

    static String limpar(String texto) {
        if (texto == null) {
            return "";
        }
        return texto.replace(";", ",").replace("\n", " ").trim();
    }
}
