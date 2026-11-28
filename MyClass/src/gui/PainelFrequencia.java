package gui;

import java.awt.BorderLayout;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import excecao.AlunoNaoEncontradoException;
import modelo.Aluno;
import modelo.RegistroFrequencia;
import servico.RelatorioAcademico;
import servico.ServicoAlunos;
import servico.ServicoFrequencia;

public final class PainelFrequencia extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DATA = DateTimeFormatter
            .ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final ServicoAlunos alunos;
    private final ServicoFrequencia frequencia;
    private final Runnable aoAlterar;
    private final JComboBox<Aluno> selecao = new JComboBox<>();
    private final JTextField data = new JTextField(12);
    private final JComboBox<String> marcacao = new JComboBox<>(new String[]{"Presença", "Falta"});
    private final JTextField justificativa = new JTextField(20);
    private final JLabel percentual = new JLabel();
    private final JLabel mensagem = TelaUtil.mensagem();
    private final JButton salvar = new JButton("Salvar chamada");
    private final DefaultTableModel modelo = TelaUtil.modelo("Data", "Registro", "Justificativa");
    private final JTable tabela = TelaUtil.tabela(modelo);
    private ArrayList<RegistroFrequencia> historico = new ArrayList<>();

    public PainelFrequencia(ServicoAlunos alunos, ServicoFrequencia frequencia, Runnable aoAlterar) {
        super(new BorderLayout(0, 10));
        this.alunos = alunos;
        this.frequencia = frequencia;
        this.aoAlterar = aoAlterar;
        TelaUtil.margem(this);
        JPanel topo = new JPanel(new BorderLayout(0, 8));
        topo.add(TelaUtil.titulo("Chamada por aluno", "Use uma nova data para registrar uma aula. Selecione uma linha do histórico para corrigi-la."), BorderLayout.NORTH);
        JPanel formulario = TelaUtil.formulario();
        TelaUtil.campo(formulario, 0, "Aluno", selecao);
        TelaUtil.campo(formulario, 1, "Data (dd/mm/aaaa)", data);
        TelaUtil.campo(formulario, 2, "Registro", marcacao);
        TelaUtil.campo(formulario, 3, "Justificativa", justificativa);
        TelaUtil.campo(formulario, 4, "Frequência", percentual);
        topo.add(formulario, BorderLayout.CENTER);
        JButton novo = new JButton("Nova chamada");
        topo.add(TelaUtil.barra(novo, salvar), BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
        add(mensagem, BorderLayout.SOUTH);

        selecao.addActionListener(e -> carregarSelecao());
        novo.addActionListener(e -> novaChamada());
        salvar.addActionListener(e -> salvar());
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int linha = tabela.getSelectedRow();
            if (!e.getValueIsAdjusting() && linha >= 0) {
                RegistroFrequencia registro = historico.get(linha);
                data.setText(DATA.format(registro.getData()));
                marcacao.setSelectedIndex(registro.isPresente() ? 0 : 1);
                justificativa.setText(registro.getJustificativa());
                mensagem.setText("Editando a chamada de " + data.getText() + ".");
            }
        });
        atualizarAlunos();
    }

    public void atualizarAlunos() {
        TelaUtil.preencherAlunos(selecao, alunos.listarAlunos());
        carregarSelecao();
    }

    private void carregarSelecao() {
        Aluno aluno = (Aluno) selecao.getSelectedItem();
        tabela.clearSelection();
        modelo.setRowCount(0);
        historico = aluno == null ? new ArrayList<RegistroFrequencia>() : aluno.getFichaFrequencia().getRegistros();
        for (RegistroFrequencia registro : historico) {
            modelo.addRow(new Object[]{DATA.format(registro.getData()),
                    registro.isPresente() ? "Presença" : "Falta", registro.getJustificativa()});
        }
        Double valor = aluno == null ? null : aluno.getFichaFrequencia().getPercentual();
        percentual.setText(RelatorioAcademico.formatarFrequencia(valor));
        salvar.setEnabled(aluno != null);
        novaChamada();
    }

    private void novaChamada() {
        tabela.clearSelection();
        data.setText("");
        marcacao.setSelectedIndex(0);
        justificativa.setText("");
        mensagem.setText(selecao.getSelectedItem() == null ? "Cadastre um aluno para registrar a chamada."
                : "Data em branco usa o dia de hoje. A justificativa é opcional.");
    }

    private void salvar() {
        Aluno aluno = (Aluno) selecao.getSelectedItem();
        if (aluno == null) {
            return;
        }
        try {
            boolean presente = marcacao.getSelectedIndex() == 0;
            String texto = data.getText().trim();
            String motivo = justificativa.getText().trim();
            int matricula = aluno.getMatricula();
            if (texto.isEmpty() && motivo.isEmpty()) {
                frequencia.registrarFrequencia(matricula, presente);
            } else {
                LocalDate dia = texto.isEmpty() ? LocalDate.now() : LocalDate.parse(texto, DATA);
                if (motivo.isEmpty()) {
                    frequencia.registrarFrequencia(matricula, presente, dia);
                } else {
                    frequencia.registrarFrequencia(matricula, presente, dia, motivo);
                }
            }
            atualizarAlunos();
            aoAlterar.run();
            mensagem.setText("Chamada salva. Frequência atualizada.");
        } catch (DateTimeParseException e) {
            TelaUtil.avisar(this, "Informe uma data válida no formato dd/mm/aaaa.");
        } catch (IOException | AlunoNaoEncontradoException | IllegalArgumentException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }
}
