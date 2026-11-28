package persistencia;

import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

final class ArquivosLocais {
    private ArquivosLocais() {
    }

    static void concluirGravacao(Path temporario, Path destino) throws IOException {
        // O arquivo de destino só é substituído depois de o temporário estar completo.
        try {
            Files.move(temporario, destino, StandardCopyOption.ATOMIC_MOVE,
                    StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporario, destino, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
