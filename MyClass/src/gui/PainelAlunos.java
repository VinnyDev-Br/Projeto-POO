package gui;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import excecao.AlunoNaoEncontradoException;
import modelo.Aluno;
import servico.ServicoAlunos;

public final class PainelAlunos extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ServicoAlunos servico;
    private final Runnable aoAlterar;
    private final JComboBox<String> modo = new JComboBox<>(new String[]{"Nome", "Nome e turma", "Matrícula"});
    private final JTextField termo = new JTextField(13);
    private final JTextField turmaBusca = new JTextField(9);
    private final DefaultTableModel modelo = TelaUtil.modelo("Matrícula", "Nome", "Turma");
    private final JTable tabela = TelaUtil.tabela(modelo);
    private final JTextField nome = new JTextField(18);
    private final JTextField turma = new JTextField(11);
    private final JButton salvar = new JButton("Cadastrar");
    private final JButton excluir = new JButton("Excluir");
    private final JLabel mensagem = TelaUtil.mensagem();
    private Integer matriculaEmEdicao;

    public PainelAlunos(ServicoAlunos servico, Runnable aoAlterar) {
        super(new BorderLayout(0, 10));
        this.servico = servico;
        this.aoAlterar = aoAlterar;
        TelaUtil.margem(this);
        JButton buscar = new JButton("Buscar");
        JButton listar = new JButton("Listar todos");
        JButton novo = new JButton("Novo aluno");
        JPanel topo = new JPanel(new BorderLayout(0, 6));
        topo.add(TelaUtil.titulo("Cadastro de alunos", "Selecione um aluno para editar ou use Novo aluno para cadastrar."), BorderLayout.NORTH);
        topo.add(TelaUtil.barra(new JLabel("Buscar por"), modo, termo, new JLabel("Turma"), turmaBusca,
                buscar, listar), BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);

        JPanel editor = new JPanel(new BorderLayout());
        JPanel campos = TelaUtil.formulario();
        TelaUtil.campo(campos, 0, "Nome do aluno", nome);
        TelaUtil.campo(campos, 1, "Turma do aluno", turma);
        editor.add(campos, BorderLayout.NORTH);
        editor.add(TelaUtil.barra(novo, salvar, excluir), BorderLayout.CENTER);
        editor.add(mensagem, BorderLayout.SOUTH);
        add(editor, BorderLayout.SOUTH);

        modo.addActionListener(e -> ajustarFiltro());
        buscar.addActionListener(e -> buscar());
        termo.addActionListener(e -> buscar());
        turmaBusca.addActionListener(e -> buscar());
        listar.addActionListener(e -> listarTodos());
        novo.addActionListener(e -> novoAluno());
        salvar.addActionListener(e -> salvar());
        excluir.addActionListener(e -> excluir());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                editarSelecao();
            }
        });
        ajustarFiltro();
        listarTodos();
    }

    private void ajustarFiltro() {
        turmaBusca.setEnabled(modo.getSelectedIndex() == 1);
        termo.setToolTipText(modo.getSelectedIndex() == 2 ? "Número da matrícula" : "Nome completo ou parte do nome");
    }

    private void novoAluno() {
        tabela.clearSelection();
        matriculaEmEdicao = null;
        nome.setText("");
        turma.setText(Aluno.TURMA_PADRAO);
        salvar.setText("Cadastrar");
        excluir.setEnabled(false);
        mensagem.setText("Informe o nome e a turma para cadastrar.");
        nome.requestFocusInWindow();
    }

    private void editarSelecao() {
        int linha = tabela.getSelectedRow();
        matriculaEmEdicao = (Integer) modelo.getValueAt(linha, 0);
        nome.setText((String) modelo.getValueAt(linha, 1));
        turma.setText((String) modelo.getValueAt(linha, 2));
        salvar.setText("Salvar edição");
        excluir.setEnabled(true);
        mensagem.setText("Editando matrícula " + matriculaEmEdicao + ".");
    }

    private void mostrar(List<Aluno> alunos) {
        modelo.setRowCount(0);
        for (Aluno aluno : alunos) {
            modelo.addRow(new Object[]{aluno.getMatricula(), aluno.getNome(), aluno.getTurma()});
        }
        novoAluno();
        mensagem.setText("Alunos encontrados: " + alunos.size());
    }

    private void listarTodos() {
        termo.setText("");
        turmaBusca.setText("");
        mostrar(servico.listarAlunos());
    }

    private void buscar() {
        try {
            String texto = termo.getText().trim();
            if (modo.getSelectedIndex() == 2) {
                ArrayList<Aluno> encontrado = new ArrayList<>();
                encontrado.add(servico.buscarAluno(Integer.parseInt(texto)));
                mostrar(encontrado);
            } else if (modo.getSelectedIndex() == 1) {
                mostrar(servico.buscarAluno(texto, turmaBusca.getText()));
            } else {
                mostrar(servico.buscarAluno(texto));
            }
        } catch (NumberFormatException e) {
            TelaUtil.avisar(this, "Digite uma matrícula numérica.");
        } catch (AlunoNaoEncontradoException e) {
            mostrar(new ArrayList<Aluno>());
            TelaUtil.avisar(this, e.getMessage());
        } catch (IllegalArgumentException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }

    private void salvar() {
        try {
            int matricula;
            String retorno;
            if (matriculaEmEdicao == null) {
                matricula = servico.cadastrar(nome.getText(), turma.getText()).getMatricula();
                retorno = "Aluno cadastrado. Matrícula " + matricula + ".";
            } else {
                matricula = matriculaEmEdicao;
                servico.editar(matricula, nome.getText(), turma.getText());
                retorno = "Cadastro atualizado.";
            }
            listarTodos();
            for (int linha = 0; linha < modelo.getRowCount(); linha++) {
                if ((Integer) modelo.getValueAt(linha, 0) == matricula) {
                    tabela.setRowSelectionInterval(linha, linha);
                    break;
                }
            }
            aoAlterar.run();
            mensagem.setText(retorno);
        } catch (IOException | AlunoNaoEncontradoException | IllegalArgumentException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }

    private void excluir() {
        if (matriculaEmEdicao == null) {
            return;
        }
        String pergunta = "Excluir a matrícula " + matriculaEmEdicao + " e todas as suas notas e chamadas?";
        int escolha = JOptionPane.showConfirmDialog(this, pergunta, "Excluir aluno",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (escolha == JOptionPane.YES_OPTION) {
            try {
                servico.excluir(matriculaEmEdicao);
                listarTodos();
                aoAlterar.run();
                mensagem.setText("Aluno excluído.");
            } catch (IOException | AlunoNaoEncontradoException e) {
                TelaUtil.avisar(this, e.getMessage());
            }
        }
    }
}
