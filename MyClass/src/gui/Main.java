package gui;

import java.awt.EventQueue;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import javax.swing.JOptionPane;
import modelo.DadosAcademicos;
import persistencia.ArquivoDados;
import servico.SessaoAcademica;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            Path caminho = Paths.get(System.getProperty("user.home"), "MyClass", "myclass.ser");
            try {
                ArquivoDados arquivo = new ArquivoDados(caminho);
                try {
                    DadosAcademicos dados = arquivo.carregar();
                    SessaoAcademica sessao = new SessaoAcademica(dados, arquivo);
                    new TelaPrincipal(sessao, arquivo).setVisible(true);
                } catch (IOException | RuntimeException e) {
                    arquivo.close();
                    throw e;
                }
            } catch (IOException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Falha ao abrir MyClass",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
