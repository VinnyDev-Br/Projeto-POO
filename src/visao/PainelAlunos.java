package visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import excecoes.AlunoDuplicadoException;
import excecoes.AlunoNaoEncontradoException;
import excecoes.DadosInvalidosException;
import modelo.Aluno;
import sistema.SistemaMyClass;

public class PainelAlunos extends PainelBase {
    private static final long serialVersionUID = 1L;

    private final DefaultTableModel modelo = Ui.modeloSomenteLeitura("Matrícula", "Nome", "E-mail", "Curso");
    private final JTable tabela = new JTable(modelo);
    private final JTextField campoBusca = new JTextField(20);
    private final JTextField campoNome = new JTextField(20);
    private final JTextField campoEmail = new JTextField(20);
    private final JTextField campoCurso = new JTextField(20);
    private ArrayList<Aluno> exibidos = new ArrayList<>();

    public PainelAlunos(SistemaMyClass sistema) {
        super(sistema);

        JButton btBuscar = new JButton("Buscar");
        JButton btTodos = new JButton("Mostrar todos");
        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Buscar por nome ou matrícula:"));
        topo.add(campoBusca);
        topo.add(btBuscar);
        topo.add(btTodos);
        btBuscar.addActionListener(e -> buscar());
        btTodos.addActionListener(e -> atualizar());
        campoBusca.addActionListener(e -> buscar());

        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                preencherFormulario();
            }
        });

        JPanel campos = new JPanel(new GridBagLayout());
        Ui.linha(campos, 0, "Nome:", campoNome);
        Ui.linha(campos, 1, "E-mail:", campoEmail);
        Ui.linha(campos, 2, "Curso:", campoCurso);

        JButton btAdicionar = new JButton("Adicionar");
        JButton btSalvar = new JButton("Salvar edição");
        JButton btRemover = new JButton("Remover");
        JButton btLimpar = new JButton("Limpar");
        JButton btExportar = new JButton("Exportar CSV");
        JPanel botoes = new JPanel(new GridLayout(0, 1, 5, 5));
        botoes.add(btAdicionar);
        botoes.add(btSalvar);
        botoes.add(btRemover);
        botoes.add(btLimpar);
        botoes.add(btExportar);
        btAdicionar.addActionListener(e -> adicionar());
        btSalvar.addActionListener(e -> editar());
        btRemover.addActionListener(e -> remover());
        btLimpar.addActionListener(e -> limparFormulario());
        btExportar.addActionListener(e -> exportar());

        JPanel formulario = new JPanel(new BorderLayout(10, 0));
        formulario.add(campos, BorderLayout.CENTER);
        formulario.add(botoes, BorderLayout.EAST);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(formulario, BorderLayout.SOUTH);
    }

    @Override
    public void atualizar() {
        campoBusca.setText("");
        carregar(sistema.getAlunos());
    }

    private void carregar(List<Aluno> alunos) {
        exibidos = new ArrayList<>(alunos);
        modelo.setRowCount(0);
        for (Aluno a : exibidos) {
            modelo.addRow(new Object[] {a.getMatricula(), a.getNome(), a.getEmail(), a.getCurso()});
        }
    }

    private Aluno alunoSelecionado() {
        int linha = tabela.getSelectedRow();
        return (linha < 0) ? null : exibidos.get(linha);
    }

    private void preencherFormulario() {
        Aluno a = alunoSelecionado();
        if (a != null) {
            campoNome.setText(a.getNome());
            campoEmail.setText(a.getEmail());
            campoCurso.setText(a.getCurso());
        }
    }

    private void limparFormulario() {
        campoNome.setText("");
        campoEmail.setText("");
        campoCurso.setText("");
        tabela.clearSelection();
    }

    private void buscar() {
        String texto = campoBusca.getText().trim();
        if (texto.isEmpty()) {
            atualizar();
            return;
        }
        List<Aluno> resultado;
        try {
            int matricula = Integer.parseInt(texto);
            resultado = new ArrayList<>();
            resultado.add(sistema.buscarAluno(matricula));
        } catch (NumberFormatException e) {
            resultado = sistema.buscarAluno(texto);
        } catch (AlunoNaoEncontradoException e) {
            resultado = new ArrayList<>();
            Ui.aviso(this, e.getMessage());
        }
        carregar(resultado);
    }

    private void adicionar() {
        try {
            sistema.cadastrarAluno(campoNome.getText(), campoEmail.getText(), campoCurso.getText());
            limparFormulario();
            atualizar();
        } catch (DadosInvalidosException | AlunoDuplicadoException e) {
            Ui.erro(this, e.getMessage());
        }
    }

    private void editar() {
        Aluno a = alunoSelecionado();
        if (a == null) {
            Ui.aviso(this, "Selecione um aluno na tabela para editar.");
            return;
        }
        try {
            sistema.editarAluno(a, campoNome.getText(), campoEmail.getText(), campoCurso.getText());
            limparFormulario();
            atualizar();
        } catch (DadosInvalidosException | AlunoDuplicadoException e) {
            Ui.erro(this, e.getMessage());
        }
    }

    private void remover() {
        Aluno a = alunoSelecionado();
        if (a == null) {
            Ui.aviso(this, "Selecione um aluno na tabela para remover.");
            return;
        }
        if (Ui.confirmar(this, "Remover " + a.getNome() + "? Todas as faltas e presenças dele serão apagadas.")) {
            sistema.removerAluno(a);
            limparFormulario();
            atualizar();
        }
    }

    private void exportar() {
        javax.swing.JFileChooser escolha = new javax.swing.JFileChooser();
        escolha.setSelectedFile(new java.io.File("alunos.csv"));
        if (escolha.showSaveDialog(this) == javax.swing.JFileChooser.APPROVE_OPTION) {
            try {
                sistema.exportarAlunosCSV(escolha.getSelectedFile());
                Ui.aviso(this, "Arquivo salvo com sucesso.");
            } catch (java.io.IOException e) {
                Ui.erro(this, "Não foi possível gravar o arquivo: " + e.getMessage());
            }
        }
    }
}
