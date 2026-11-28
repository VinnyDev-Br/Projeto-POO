package gui;

import java.awt.BorderLayout;
import java.io.IOException;
import javax.swing.*;
import excecao.AlunoNaoEncontradoException;
import excecao.NotaInvalidaException;
import modelo.Aluno;
import modelo.Boletim;
import servico.RelatorioAcademico;
import servico.ServicoAlunos;
import servico.ServicoNotas;

public final class PainelNotas extends JPanel {
    private static final long serialVersionUID = 1L;
    private final ServicoAlunos alunos;
    private final ServicoNotas notas;
    private final Runnable aoAlterar;
    private final JComboBox<Aluno> selecao = new JComboBox<>();
    private final JTextField[] campos = new JTextField[Boletim.QUANTIDADE_AVALIACOES];
    private final JButton salvar = new JButton("Salvar notas");
    private final JLabel media = new JLabel();
    private final JLabel mensagem = TelaUtil.mensagem();

    public PainelNotas(ServicoAlunos alunos, ServicoNotas notas, Runnable aoAlterar) {
        super(new BorderLayout(0, 12));
        this.alunos = alunos;
        this.notas = notas;
        this.aoAlterar = aoAlterar;
        TelaUtil.margem(this);
        add(TelaUtil.titulo("Notas e média", "Use notas de 0 a 10. Deixe o campo vazio para manter a avaliação pendente."), BorderLayout.NORTH);
        JPanel formulario = TelaUtil.formulario();
        TelaUtil.campo(formulario, 0, "Aluno", selecao);
        for (int i = 0; i < campos.length; i++) {
            campos[i] = new JTextField(10);
            TelaUtil.campo(formulario, i + 1, "AV" + (i + 1), campos[i]);
        }
        TelaUtil.campo(formulario, campos.length + 1, "Média", media);
        JPanel area = new JPanel(new BorderLayout(0, 8));
        area.add(formulario, BorderLayout.NORTH);
        area.add(TelaUtil.barra(salvar), BorderLayout.CENTER);
        area.add(mensagem, BorderLayout.SOUTH);
        JPanel corpo = new JPanel(new BorderLayout());
        corpo.add(area, BorderLayout.NORTH);
        add(corpo, BorderLayout.CENTER);

        selecao.addActionListener(e -> carregarSelecao());
        salvar.addActionListener(e -> salvar());
        atualizarAlunos();
    }

    public void atualizarAlunos() {
        TelaUtil.preencherAlunos(selecao, alunos.listarAlunos());
        carregarSelecao();
    }

    private void carregarSelecao() {
        Aluno aluno = (Aluno) selecao.getSelectedItem();
        for (int i = 0; i < campos.length; i++) {
            Double nota = aluno == null ? null : aluno.getBoletim().getNota(i + 1);
            campos[i].setText(nota == null ? "" : RelatorioAcademico.formatarNota(nota));
            campos[i].setEnabled(aluno != null);
        }
        Double valor = aluno == null ? null : aluno.getBoletim().calcularMedia();
        media.setText(RelatorioAcademico.formatarMedia(valor));
        salvar.setEnabled(aluno != null);
        mensagem.setText(aluno == null ? "Cadastre um aluno para lançar notas." : " ");
    }

    private Double lerNota(int indice) {
        String texto = campos[indice].getText().trim().replace(',', '.');
        if (texto.isEmpty()) {
            return null;
        }
        try {
            return Double.valueOf(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Digite um número na AV" + (indice + 1) + ".");
        }
    }

    private void salvar() {
        Aluno aluno = (Aluno) selecao.getSelectedItem();
        if (aluno == null) {
            return;
        }
        try {
            notas.salvarNotas(aluno.getMatricula(), lerNota(0), lerNota(1), lerNota(2));
            atualizarAlunos();
            aoAlterar.run();
            mensagem.setText("Notas salvas. Média atualizada.");
        } catch (NotaInvalidaException e) {
            TelaUtil.avisar(this, e.getMessage());
        } catch (IOException | AlunoNaoEncontradoException | IllegalArgumentException e) {
            TelaUtil.avisar(this, e.getMessage());
        }
    }
}
