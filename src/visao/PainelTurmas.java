package visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import excecoes.DadosInvalidosException;
import modelo.Aluno;
import modelo.Turma;
import sistema.SistemaMyClass;

public class PainelTurmas extends PainelBase {
    private static final long serialVersionUID = 1L;

    private final DefaultListModel<Turma> modeloTurmas = new DefaultListModel<>();
    private final JList<Turma> listaTurmas = new JList<>(modeloTurmas);
    private final DefaultListModel<Aluno> modeloAlunosTurma = new DefaultListModel<>();
    private final JList<Aluno> listaAlunosTurma = new JList<>(modeloAlunosTurma);
    private final JComboBox<Aluno> comboAlunos = new JComboBox<>();
    private final JTextField campoNomeTurma = new JTextField(14);

    public PainelTurmas(SistemaMyClass sistema) {
        super(sistema);
        setLayout(new GridLayout(1, 2, 12, 0));

        listaTurmas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaTurmas.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                carregarAlunosDaTurma();
            }
        });

        JButton btCriar = new JButton("Criar turma");
        JButton btRemoverTurma = new JButton("Remover turma");
        btCriar.addActionListener(e -> criarTurma());
        btRemoverTurma.addActionListener(e -> removerTurma());
        JPanel rodapeEsq = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rodapeEsq.add(campoNomeTurma);
        rodapeEsq.add(btCriar);
        rodapeEsq.add(btRemoverTurma);

        JPanel esquerda = new JPanel(new BorderLayout(0, 8));
        esquerda.setBorder(BorderFactory.createTitledBorder("Turmas"));
        esquerda.add(new JScrollPane(listaTurmas), BorderLayout.CENTER);
        esquerda.add(rodapeEsq, BorderLayout.SOUTH);

        JButton btAdicionar = new JButton("Adicionar à turma");
        JButton btTirar = new JButton("Remover da turma");
        btAdicionar.addActionListener(e -> adicionarAluno());
        btTirar.addActionListener(e -> removerAluno());
        JPanel rodapeDir = new JPanel(new FlowLayout(FlowLayout.LEFT));
        rodapeDir.add(comboAlunos);
        rodapeDir.add(btAdicionar);
        rodapeDir.add(btTirar);

        JPanel direita = new JPanel(new BorderLayout(0, 8));
        direita.setBorder(BorderFactory.createTitledBorder("Alunos da turma selecionada"));
        direita.add(new JScrollPane(listaAlunosTurma), BorderLayout.CENTER);
        direita.add(rodapeDir, BorderLayout.SOUTH);

        add(esquerda);
        add(direita);
    }

    @Override
    public void atualizar() {
        Turma selecionada = listaTurmas.getSelectedValue();
        modeloTurmas.clear();
        for (Turma t : sistema.getTurmas()) {
            modeloTurmas.addElement(t);
        }
        comboAlunos.removeAllItems();
        for (Aluno a : sistema.getAlunos()) {
            comboAlunos.addItem(a);
        }
        if (selecionada != null) {
            listaTurmas.setSelectedValue(selecionada, true);
        }
        carregarAlunosDaTurma();
    }

    private void carregarAlunosDaTurma() {
        modeloAlunosTurma.clear();
        Turma t = listaTurmas.getSelectedValue();
        if (t != null) {
            for (Aluno a : t.getAlunos()) {
                modeloAlunosTurma.addElement(a);
            }
        }
    }

    private void criarTurma() {
        try {
            sistema.criarTurma(campoNomeTurma.getText());
            campoNomeTurma.setText("");
            atualizar();
        } catch (DadosInvalidosException e) {
            Ui.erro(this, e.getMessage());
        }
    }

    private void removerTurma() {
        Turma t = listaTurmas.getSelectedValue();
        if (t == null) {
            Ui.aviso(this, "Selecione uma turma.");
            return;
        }
        if (Ui.confirmar(this, "Remover a turma " + t.getNome() + " e todas as suas chamadas?")) {
            sistema.removerTurma(t);
            atualizar();
        }
    }

    private void adicionarAluno() {
        Turma t = listaTurmas.getSelectedValue();
        Aluno a = (Aluno) comboAlunos.getSelectedItem();
        if (t == null || a == null) {
            Ui.aviso(this, "Selecione uma turma e um aluno.");
            return;
        }
        sistema.matricularNaTurma(t, a);
        carregarAlunosDaTurma();
    }

    private void removerAluno() {
        Turma t = listaTurmas.getSelectedValue();
        Aluno a = listaAlunosTurma.getSelectedValue();
        if (t == null || a == null) {
            Ui.aviso(this, "Selecione uma turma e um aluno da lista da direita.");
            return;
        }
        sistema.removerDaTurma(t, a);
        carregarAlunosDaTurma();
    }
}
