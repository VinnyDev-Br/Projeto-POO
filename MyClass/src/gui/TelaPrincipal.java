package gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import modelo.Pessoa;
import modelo.Professor;
import persistencia.ArquivoDados;
import servico.ServicoAlunos;
import servico.ServicoFrequencia;
import servico.ServicoNotas;
import servico.SessaoAcademica;

public final class TelaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;
    private final ArquivoDados arquivo;
    private final ServicoAlunos alunos;
    private final PainelNotas painelNotas;
    private final PainelFrequencia painelFrequencia;
    private final PainelRelatorio relatorio;
    private final JTabbedPane abas = new JTabbedPane();

    public TelaPrincipal(SessaoAcademica sessao, ArquivoDados arquivo) {
        super("MyClass · Diário de classe");
        this.arquivo = arquivo;
        alunos = new ServicoAlunos(sessao);
        relatorio = new PainelRelatorio(alunos);
        painelNotas = new PainelNotas(alunos, new ServicoNotas(sessao), relatorio::atualizar);
        painelFrequencia = new PainelFrequencia(alunos, new ServicoFrequencia(sessao), relatorio::atualizar);
        abas.addTab("Alunos", new PainelAlunos(alunos, this::atualizarCadastro));
        abas.addTab("Notas", painelNotas);
        abas.addTab("Frequência", painelFrequencia);
        abas.addTab("Relatório", relatorio);
        add(cabecalho(sessao.getProfessor()), BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
        JLabel rodape = new JLabel("Cadastro local  ·  " + arquivo.getCaminho());
        rodape.setBorder(BorderFactory.createEmptyBorder(5, 16, 7, 16));
        add(rodape, BorderLayout.SOUTH);
        setJMenuBar(menu());
        setMinimumSize(new Dimension(780, 580));
        setSize(1000, 670);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                encerrar();
            }
        });
    }

    private JPanel cabecalho(Professor professor) {
        JPanel painel = new JPanel(new BorderLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(11, 16, 11, 16));
        painel.setBackground(new Color(27, 66, 75));
        JLabel marca = new JLabel("MyClass");
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 23f));
        marca.setForeground(Color.WHITE);
        JLabel disciplina = new JLabel(professor.getNome() + "  ·  " + professor.getDisciplina());
        disciplina.setForeground(Color.WHITE);
        painel.add(marca, BorderLayout.WEST);
        painel.add(disciplina, BorderLayout.EAST);
        return painel;
    }

    private JMenuBar menu() {
        JMenuBar barra = new JMenuBar();
        JMenu arquivoMenu = new JMenu("Arquivo");
        JMenuItem exportar = new JMenuItem("Exportar relatório CSV");
        JMenuItem sair = new JMenuItem("Sair");
        exportar.addActionListener(e -> {
            abas.setSelectedComponent(relatorio);
            relatorio.escolherDestino();
        });
        sair.addActionListener(e -> encerrar());
        arquivoMenu.add(exportar);
        arquivoMenu.addSeparator();
        arquivoMenu.add(sair);
        JMenu consulta = new JMenu("Consulta");
        JMenuItem participantes = new JMenuItem("Participantes");
        participantes.addActionListener(e -> mostrarParticipantes());
        consulta.add(participantes);
        barra.add(arquivoMenu);
        barra.add(consulta);
        return barra;
    }

    private void mostrarParticipantes() {
        DefaultTableModel modelo = TelaUtil.modelo("Nome", "Papel");
        // Polimorfismo: o Java escolhe getPapel() pelo tipo real de cada objeto.
        for (Pessoa pessoa : alunos.listarParticipantes()) {
            modelo.addRow(new Object[]{pessoa.getNome(), pessoa.getPapel()});
        }
        JScrollPane rolagem = new JScrollPane(TelaUtil.tabela(modelo));
        rolagem.setPreferredSize(new Dimension(400, 220));
        JOptionPane.showMessageDialog(this, rolagem, "Participantes", JOptionPane.PLAIN_MESSAGE);
    }

    private void atualizarCadastro() {
        painelNotas.atualizarAlunos();
        painelFrequencia.atualizarAlunos();
        relatorio.atualizar();
    }

    private void encerrar() {
        try {
            arquivo.close();
            dispose();
        } catch (IOException e) {
            TelaUtil.avisar(this, "Falha ao fechar o cadastro. " + e.getMessage());
        }
    }
}
