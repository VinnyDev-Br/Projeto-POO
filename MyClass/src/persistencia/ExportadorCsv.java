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
