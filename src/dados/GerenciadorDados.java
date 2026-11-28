package dados;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;

import modelo.Exportavel;

public class GerenciadorDados {

    public static boolean salvar(BancoDados banco, String nomeArquivo) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(nomeArquivo))) {
            out.writeObject(banco);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static BancoDados carregar(String nomeArquivo) {
        File arq = new File(nomeArquivo);
        if (arq.exists() && arq.isFile() && arq.length() > 0) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(arq))) {
                return (BancoDados) in.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
        return new BancoDados();
    }

    public static boolean salvarObjeto(Serializable objeto, String nomeArquivo) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(nomeArquivo))) {
            out.writeObject(objeto);
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static Object carregarObjeto(String nomeArquivo) {
        File arq = new File(nomeArquivo);
        if (arq.exists() && arq.isFile() && arq.length() > 0) {
            try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(arq))) {
                return in.readObject();
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    public static void exportarCSV(List<? extends Exportavel> linhas, String cabecalho, File destino)
            throws IOException {
        try (PrintWriter pw = new PrintWriter(
                new OutputStreamWriter(new FileOutputStream(destino), StandardCharsets.UTF_8))) {
            pw.print('\uFEFF');
            pw.println(cabecalho);
            for (Exportavel e : linhas) {
                pw.println(e.paraLinhaCSV());
            }
        }
    }
}
