package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Aluno;

final class TelaUtil {
    private TelaUtil() {
    }

    static JPanel titulo(String texto, String orientacao) {
        JPanel painel = new JPanel(new BorderLayout(0, 4));
        JLabel titulo = new JLabel(texto);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 20f));
        painel.add(titulo, BorderLayout.NORTH);
        painel.add(new JLabel(orientacao), BorderLayout.CENTER);
        return painel;
    }

    static void margem(JPanel painel) {
        painel.setBorder(BorderFactory.createEmptyBorder(14, 16, 14, 16));
    }

    static JPanel formulario() {
        return new JPanel(new GridBagLayout());
    }

    static void campo(JPanel painel, int linha, String texto, JComponent entrada) {
        GridBagConstraints posicao = new GridBagConstraints();
        posicao.gridy = linha;
        posicao.gridx = 0;
        posicao.anchor = GridBagConstraints.LINE_START;
        posicao.insets = new Insets(3, 0, 3, 8);
        JLabel rotulo = new JLabel(texto);
        rotulo.setLabelFor(entrada);
        painel.add(rotulo, posicao);
        posicao.gridx = 1;
        posicao.weightx = 1;
        posicao.fill = GridBagConstraints.HORIZONTAL;
        painel.add(entrada, posicao);
    }

    static JPanel barra(Component... itens) {
        JPanel painel = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 4));
        for (Component item : itens) {
            painel.add(item);
        }
        return painel;
    }

    static DefaultTableModel modelo(String... colunas) {
        return new DefaultTableModel(colunas, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
    }

    static JTable tabela(DefaultTableModel modelo) {
        JTable tabela = new JTable(modelo);
        tabela.setRowHeight(25);
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getTableHeader().setReorderingAllowed(false);
        return tabela;
    }

    static void preencherAlunos(JComboBox<Aluno> caixa, List<Aluno> alunos) {
        Aluno anterior = (Aluno) caixa.getSelectedItem();
        DefaultComboBoxModel<Aluno> modelo = new DefaultComboBoxModel<>();
        for (Aluno aluno : alunos) {
            modelo.addElement(aluno);
        }
        caixa.setModel(modelo);
        int indice = modelo.getIndexOf(anterior);
        if (indice >= 0) {
            caixa.setSelectedIndex(indice);
        }
    }

    static JLabel mensagem() {
        JLabel mensagem = new JLabel(" ");
        mensagem.setForeground(new Color(17, 83, 72));
        return mensagem;
    }

    static void avisar(Component pai, String mensagem) {
        JOptionPane.showMessageDialog(pai, mensagem, "MyClass", JOptionPane.WARNING_MESSAGE);
    }
}
