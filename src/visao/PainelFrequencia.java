package visao;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import modelo.Aluno;
import modelo.Aula;
import modelo.StatusPresenca;
import modelo.Turma;
import sistema.SistemaMyClass;

public class PainelFrequencia extends PainelBase {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final String PLACEHOLDER = "Selecione a turma...";
    private static final Color COR_PRESENTE = new Color(212, 240, 212);
    private static final Color COR_FALTA = new Color(248, 215, 215);
    private static final Color COR_JUSTIFICADA = new Color(255, 242, 200);

    private final CalendarioPanel calendario = new CalendarioPanel();
    private final JLabel lblDia = new JLabel();
    private final JComboBox<Object> comboTurma = new JComboBox<>();
    private final JTextField campoDescricao = new JTextField(20);
    private final JPanel etapaTurma = new JPanel(new BorderLayout(8, 6));
    private final JLabel dica = new JLabel("", SwingConstants.CENTER);
    private final JPanel listaAlunos = new JPanel(new GridLayout(0, 1, 0, 4));
    private final CardLayout cartoes = new CardLayout();
    private final JPanel areaCentral = new JPanel(cartoes);
    private final JPanel rodape = new JPanel(new BorderLayout());
    private final JLabel lblResumo = new JLabel(" ");
    private final ArrayList<LinhaChamada> linhas = new ArrayList<>();
    private LocalDate dataSelecionada = null;
    private boolean atualizando = false;

    public PainelFrequencia(SistemaMyClass sistema) {
        super(sistema);

        JPanel esquerda = new JPanel(new BorderLayout());
        esquerda.add(calendario, BorderLayout.NORTH);
        calendario.addOuvinteDia(this::diaSelecionado);

        lblDia.setFont(lblDia.getFont().deriveFont(Font.BOLD, 14f));
        JPanel campos = new JPanel(new GridBagLayout());
        Ui.linha(campos, 0, "Turma:", comboTurma);
        Ui.linha(campos, 1, "Conteúdo da aula (opcional):", campoDescricao);
        etapaTurma.setBorder(BorderFactory.createTitledBorder("2. Escolha a turma"));
        etapaTurma.add(lblDia, BorderLayout.NORTH);
        etapaTurma.add(campos, BorderLayout.CENTER);
        etapaTurma.setVisible(false);
        comboTurma.addActionListener(e -> {
            if (!atualizando) {
                carregarOuAguardar();
                revalidate();
                repaint();
            }
        });
        campoDescricao.addFocusListener(new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent e) {
                salvarDescricao();
            }
        });

        dica.setFont(dica.getFont().deriveFont(Font.ITALIC, 14f));
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.add(listaAlunos, BorderLayout.NORTH);
        JScrollPane rolagem = new JScrollPane(envoltorio);
        rolagem.getVerticalScrollBar().setUnitIncrement(16);
        areaCentral.add(dica, "dica");
        areaCentral.add(rolagem, "lista");
        mostrarDica("Selecione um dia no calendário para começar a chamada.");

        JButton btTodosPresentes = new JButton("Marcar todos presentes");
        JButton btFinalizar = new JButton("Finalizar chamada");
        btTodosPresentes.addActionListener(e -> marcarTodosPresentes());
        btFinalizar.addActionListener(e -> finalizarChamada());
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btTodosPresentes);
        botoes.add(btFinalizar);
        rodape.add(lblResumo, BorderLayout.NORTH);
        rodape.add(botoes, BorderLayout.SOUTH);
        rodape.setVisible(false);

        JPanel direita = new JPanel(new BorderLayout(0, 8));
        direita.add(etapaTurma, BorderLayout.NORTH);
        direita.add(areaCentral, BorderLayout.CENTER);
        direita.add(rodape, BorderLayout.SOUTH);

        add(esquerda, BorderLayout.WEST);
        add(direita, BorderLayout.CENTER);
    }

    @Override
    public void atualizar() {
        atualizando = true;
        Object selecionada = comboTurma.getSelectedItem();
        comboTurma.removeAllItems();
        comboTurma.addItem(PLACEHOLDER);
        for (Turma t : sistema.getTurmas()) {
            comboTurma.addItem(t);
        }
        if (selecionada instanceof Turma) {
            comboTurma.setSelectedItem(selecionada);
        }
        atualizando = false;
        if (dataSelecionada != null) {
            carregarOuAguardar();
        }
    }

    private void diaSelecionado(LocalDate data) {
        dataSelecionada = data;
        lblDia.setText("Aula de " + data.format(FMT) + " ("
                + data.getDayOfWeek().getDisplayName(TextStyle.FULL, PT_BR) + ")");
        etapaTurma.setVisible(true);
        carregarOuAguardar();
        revalidate();
        repaint();
    }

    private Turma turmaSelecionada() {
        Object o = comboTurma.getSelectedItem();
        return (o instanceof Turma) ? (Turma) o : null;
    }

    private void mostrarDica(String texto) {
        dica.setText(texto);
        cartoes.show(areaCentral, "dica");
        rodape.setVisible(false);
    }

    private void carregarOuAguardar() {
        if (dataSelecionada == null) {
            mostrarDica("Selecione um dia no calendário para começar a chamada.");
            return;
        }
        if (comboTurma.getItemCount() <= 1) {
            mostrarDica("Nenhuma turma cadastrada. Crie turmas e matricule alunos na aba Turmas.");
            return;
        }
        Turma turma = turmaSelecionada();
        if (turma == null) {
            campoDescricao.setText("");
            mostrarDica("Agora selecione a turma para ver a lista de alunos.");
            return;
        }
        carregarAlunos(turma);
    }

    private void carregarAlunos(Turma turma) {
        Aula aula = sistema.buscarAula(turma, dataSelecionada);
        campoDescricao.setText(aula == null ? "" : aula.getDescricao());

        linhas.clear();
        listaAlunos.removeAll();
        ArrayList<Aluno> alunos = turma.getAlunos();
        if (alunos.isEmpty()) {
            mostrarDica("Essa turma ainda não tem alunos. Matricule alunos na aba Turmas.");
            return;
        }
        for (Aluno a : alunos) {
            StatusPresenca status = (aula == null) ? null : sistema.getStatus(a, aula);
            LinhaChamada linha = new LinhaChamada(a, status);
            linhas.add(linha);
            listaAlunos.add(linha);
        }
        cartoes.show(areaCentral, "lista");
        rodape.setVisible(true);
        atualizarResumo();
        listaAlunos.revalidate();
        listaAlunos.repaint();
    }

    private Aula garantirAula() {
        Turma turma = turmaSelecionada();
        Aula aula = sistema.buscarAula(turma, dataSelecionada);
        if (aula == null) {
            aula = sistema.criarAula(turma, dataSelecionada, campoDescricao.getText());
        }
        return aula;
    }

    private void registrar(LinhaChamada linha, StatusPresenca status) {
        sistema.registrarFrequencia(linha.aluno, garantirAula(), status);
        linha.status = status;
        linha.atualizarVisual();
        atualizarResumo();
    }

    private void alternar(LinhaChamada linha, StatusPresenca alvo) {
        registrar(linha, linha.status == alvo ? StatusPresenca.FALTA : alvo);
    }

    private void marcarTodosPresentes() {
        for (LinhaChamada l : linhas) {
            if (l.status != StatusPresenca.PRESENTE) {
                registrar(l, StatusPresenca.PRESENTE);
            }
        }
    }

    private void finalizarChamada() {
        for (LinhaChamada l : linhas) {
            if (l.status == null) {
                registrar(l, StatusPresenca.FALTA);
            }
        }
        salvarDescricao();
        int[] c = contar();
        Ui.aviso(this, "Chamada de " + dataSelecionada.format(FMT) + " finalizada.\nPresentes: " + c[0]
                + "   Faltas: " + c[1] + "   Justificadas: " + c[2]);
    }

    private void salvarDescricao() {
        Turma turma = turmaSelecionada();
        if (dataSelecionada == null || turma == null) {
            return;
        }
        Aula aula = sistema.buscarAula(turma, dataSelecionada);
        String texto = campoDescricao.getText().trim();
        if (aula != null && !aula.getDescricao().equals(texto)) {
            aula.setDescricao(texto);
            sistema.salvar();
        }
    }

    private int[] contar() {
        int[] c = new int[4];
        for (LinhaChamada l : linhas) {
            if (l.status == null) {
                c[3]++;
            } else if (l.status == StatusPresenca.PRESENTE) {
                c[0]++;
            } else if (l.status == StatusPresenca.FALTA) {
                c[1]++;
            } else {
                c[2]++;
            }
        }
        return c;
    }

    private void atualizarResumo() {
        int[] c = contar();
        lblResumo.setText("Presentes: " + c[0] + "   |   Faltas: " + c[1]
                + "   |   Justificadas: " + c[2] + "   |   Aguardando: " + c[3]);
    }

    private class LinhaChamada extends JPanel {
        private static final long serialVersionUID = 1L;

        private final Aluno aluno;
        private StatusPresenca status;
        private final JLabel lblStatus = new JLabel("", SwingConstants.CENTER);
        private final Color corPadrao;

        LinhaChamada(Aluno aluno, StatusPresenca status) {
            super(new BorderLayout(10, 0));
            this.aluno = aluno;
            this.status = status;
            this.corPadrao = getBackground();
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(200, 200, 200)),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));

            JLabel lblNome = new JLabel(aluno.toString());
            lblNome.setFont(lblNome.getFont().deriveFont(Font.PLAIN, 14f));

            lblStatus.setPreferredSize(new Dimension(130, 24));
            lblStatus.setFont(lblStatus.getFont().deriveFont(Font.BOLD));
            JButton btPresente = new JButton("Presente");
            JButton btJustificar = new JButton("Justificar falta");
            btPresente.addActionListener(e -> alternar(this, StatusPresenca.PRESENTE));
            btJustificar.addActionListener(e -> alternar(this, StatusPresenca.JUSTIFICADA));

            JPanel direita = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
            direita.setOpaque(false);
            direita.add(lblStatus);
            direita.add(btPresente);
            direita.add(btJustificar);

            add(lblNome, BorderLayout.CENTER);
            add(direita, BorderLayout.EAST);
            atualizarVisual();
        }

        void atualizarVisual() {
            if (status == null) {
                lblStatus.setText("Aguardando");
                setBackground(corPadrao);
            } else {
                lblStatus.setText(status.toString());
                setBackground(status == StatusPresenca.PRESENTE ? COR_PRESENTE
                        : status == StatusPresenca.FALTA ? COR_FALTA : COR_JUSTIFICADA);
            }
        }
    }
}
