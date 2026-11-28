package visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import modelo.Aluno;
import modelo.StatusPresenca;
import modelo.Turma;
import sistema.SistemaMyClass;

public class PainelRelatorio extends PainelBase {
    private static final long serialVersionUID = 1L;
    private static final String TODAS = "Todas as turmas";

    private final JComboBox<Object> comboTurma = new JComboBox<>();
    private final DefaultTableModel modelo = Ui.modeloSomenteLeitura(
            "Matrícula", "Nome", "Aulas", "Presenças", "Faltas", "Justificadas", "% Presença", "Situação");
    private final JTable tabela = new JTable(modelo);
    private boolean atualizando = false;

    public PainelRelatorio(SistemaMyClass sistema) {
        super(sistema);

        JButton btAtualizar = new JButton("Atualizar");
        JButton btExportar = new JButton("Exportar frequência (CSV)");
        btAtualizar.addActionListener(e -> carregar());
        btExportar.addActionListener(e -> exportar());
        comboTurma.addActionListener(e -> {
            if (!atualizando) {
                carregar();
            }
        });

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Turma:"));
        topo.add(comboTurma);
        topo.add(btAtualizar);
        topo.add(btExportar);

        JLabel legenda = new JLabel("Reprovado por falta: mais de "
                + (int) (SistemaMyClass.LIMITE_FALTAS * 100) + "% de faltas (justificadas não contam).");

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(legenda, BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        atualizando = true;
        Object selecionado = comboTurma.getSelectedItem();
        comboTurma.removeAllItems();
        comboTurma.addItem(TODAS);
        for (Turma t : sistema.getTurmas()) {
            comboTurma.addItem(t);
        }
        if (selecionado != null) {
            comboTurma.setSelectedItem(selecionado);
        }
        atualizando = false;
        carregar();
    }

    private Turma turmaSelecionada() {
        Object o = comboTurma.getSelectedItem();
        return (o instanceof Turma) ? (Turma) o : null;
    }

    private void carregar() {
        Turma turma = turmaSelecionada();
        ArrayList<Aluno> alunos = (turma == null) ? sistema.getAlunos() : turma.getAlunos();
        modelo.setRowCount(0);
        for (Aluno a : alunos) {
            modelo.addRow(new Object[] {
                a.getMatricula(),
                a.getNome(),
                sistema.totalAulas(a, turma),
                sistema.contar(a, StatusPresenca.PRESENTE, turma),
                sistema.contar(a, StatusPresenca.FALTA, turma),
                sistema.contar(a, StatusPresenca.JUSTIFICADA, turma),
                String.format("%.1f%%", sistema.percentualPresenca(a, turma)),
                sistema.situacao(a, turma)
            });
        }
    }

    private void exportar() {
        JFileChooser escolha = new JFileChooser();
        escolha.setSelectedFile(new File("frequencia.csv"));
        if (escolha.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                sistema.exportarFrequenciaCSV(escolha.getSelectedFile(), turmaSelecionada());
                Ui.aviso(this, "Arquivo salvo com sucesso.");
            } catch (IOException e) {
                Ui.erro(this, "Não foi possível gravar o arquivo: " + e.getMessage());
            }
        }
    }
}
