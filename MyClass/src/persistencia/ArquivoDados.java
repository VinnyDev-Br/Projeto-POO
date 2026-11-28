package persistencia;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.channels.FileChannel;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import modelo.DadosAcademicos;
import servico.GravadorDados;

public final class ArquivoDados implements GravadorDados, AutoCloseable {
    private final Path arquivo;
    private final FileChannel canalDeUso;

    public ArquivoDados(Path arquivo) throws IOException {
        this.arquivo = arquivo.toAbsolutePath().normalize();
        Files.createDirectories(this.arquivo.getParent());
        Path caminhoDaTrava = this.arquivo.resolveSibling(this.arquivo.getFileName() + ".lock");
        canalDeUso = FileChannel.open(caminhoDaTrava,
                StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            if (canalDeUso.tryLock() == null) {
                throw new IOException("O cadastro já está aberto em outra janela do MyClass.");
            }
        } catch (OverlappingFileLockException e) {
            canalDeUso.close();
            throw new IOException("O cadastro já está em uso.", e);
        } catch (IOException e) {
            canalDeUso.close();
            throw e;
        }
    }

    public DadosAcademicos carregar() throws IOException {
        try (InputStream fluxo = Files.newInputStream(arquivo);
             ObjectInputStream entrada = new ObjectInputStream(fluxo)) {
            Object objeto = entrada.readObject();
            if (!(objeto instanceof DadosAcademicos)) {
                throw new IOException("O arquivo não contém um cadastro do MyClass.");
            }
            return (DadosAcademicos) objeto;
        } catch (NoSuchFileException e) {
            return new DadosAcademicos(); // Primeira execução do programa.
        } catch (IOException | ClassNotFoundException e) {
            throw new IOException("Falha ao ler " + arquivo + ". O cadastro foi preservado.", e);
        }
    }

    @Override
    public void salvar(DadosAcademicos dados) throws IOException {
        Path temporario = Files.createTempFile(arquivo.getParent(), "myclass-", ".tmp");
        try {
            try (OutputStream fluxo = Files.newOutputStream(temporario);
                 ObjectOutputStream saida = new ObjectOutputStream(fluxo)) {
                saida.writeObject(dados);
            }
            ArquivosLocais.concluirGravacao(temporario, arquivo);
        } catch (IOException e) {
            throw new IOException("Falha ao salvar o cadastro em " + arquivo + ".", e);
        } finally {
            Files.deleteIfExists(temporario);
        }
    }

    public Path getCaminho() {
        return arquivo;
    }

    @Override
    public void close() throws IOException {
        // O fechamento do canal também libera a trava para a próxima execução.
        canalDeUso.close();
    }
}
