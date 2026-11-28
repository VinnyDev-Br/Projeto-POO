package gui;

import java.awt.BorderLayout;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Locale;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import persistencia.ExportadorCsv;
import servico.RelatorioAcademico;
import servico.ServicoAlunos;

public final class PainelRelatorio extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ServicoAlunos alunos;
    private final DefaultTableModel modelo = TelaUtil.modelo(RelatorioAcademico.colunas());
    private final JLabel mensagem = TelaUtil.mensagem();
    private ArrayList<String[]> linhas = new ArrayList<>();

    public PainelRelatorio(ServicoAlunos alunos) {
        super(new BorderLayout(0, 10));
        this.alunos = alunos;
        TelaUtil.margem(this);
        add(TelaUtil.titulo("Relatório da turma", "O traço indica um dado pendente. A situação usa a média antes do arredondamento para exibição."), BorderLayout.NORTH);
        JTable tabela = TelaUtil.tabela(modelo);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabela.getColumnModel().getColumn(8).setPreferredWidth(125);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        JButton exportar = new JButton("Exportar CSV");
        exportar.addActionListener(e -> escolherDestino());
        add(TelaUtil.barra(exportar, mensagem), BorderLayout.SOUTH);
        atualizar();
    }

    public void atualizar() {
        linhas = RelatorioAcademico.linhas(alunos.listarAlunos());
        modelo.setRowCount(0);
        for (String[] linha : linhas) {
            modelo.addRow(linha);
        }
        mensagem.setText("Alunos no relatório: " + linhas.size());
    }

    public void exportarPara(Path destino) throws IOException {
        ExportadorCsv.exportar(destino, RelatorioAcademico.colunas(), linhas);
    }

    public void escolherDestino() {
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Exportar relatório da turma");
        seletor.setFileFilter(new FileNameExtensionFilter("Relatório CSV (*.csv)", "csv"));
        seletor.setSelectedFile(new File("relatorio-myclass.csv"));
        if (seletor.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        Path destino = seletor.getSelectedFile().toPath().toAbsolutePath();
        String nome = destino.getFileName().toString();
        if (!nome.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            destino = destino.resolveSibling(nome + ".csv");
        }
        if (Files.exists(destino)) {
            int escolha = JOptionPane.showConfirmDialog(this, "Substituir " + destino.getFileName() + "?",
                    "Exportar CSV", JOptionPane.YES_NO_OPTION);
            if (escolha != JOptionPane.YES_OPTION) {
                return;
            }
        }
        try {
            exportarPara(destino);
            mensagem.setText("Relatório exportado.");
            JOptionPane.showMessageDialog(this, "Relatório salvo em " + destino);
        } catch (IOException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }
}
