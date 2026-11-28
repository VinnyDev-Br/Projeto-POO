package visao;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class CalendarioPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Locale PT_BR = Locale.forLanguageTag("pt-BR");
    private static final Color COR_SELECIONADO = new Color(47, 111, 222);
    private static final Color COR_HOVER = new Color(215, 228, 250);
    private static final Color COR_DIA = new Color(250, 250, 250);

    private YearMonth mes = YearMonth.now();
    private LocalDate selecionada = null;
    private final JLabel titulo = new JLabel("", SwingConstants.CENTER);
    private final JPanel grade = new JPanel(new GridLayout(0, 7, 2, 2));
    private final ArrayList<Consumer<LocalDate>> ouvintes = new ArrayList<>();

    public CalendarioPanel() {
        super(new BorderLayout(0, 6));
        setBorder(BorderFactory.createTitledBorder("1. Escolha o dia"));

        JButton btAnoAnterior = botaoNavegacao("«");
        JButton btMesAnterior = botaoNavegacao("<");
        JButton btMesProximo = botaoNavegacao(">");
        JButton btAnoProximo = botaoNavegacao("»");
        btAnoAnterior.addActionListener(e -> mudarMes(mes.minusYears(1)));
        btMesAnterior.addActionListener(e -> mudarMes(mes.minusMonths(1)));
        btMesProximo.addActionListener(e -> mudarMes(mes.plusMonths(1)));
        btAnoProximo.addActionListener(e -> mudarMes(mes.plusYears(1)));

        JPanel navEsquerda = new JPanel(new GridLayout(1, 2, 2, 0));
        navEsquerda.add(btAnoAnterior);
        navEsquerda.add(btMesAnterior);
        JPanel navDireita = new JPanel(new GridLayout(1, 2, 2, 0));
        navDireita.add(btMesProximo);
        navDireita.add(btAnoProximo);

        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 14f));
        JPanel cabecalho = new JPanel(new BorderLayout(4, 0));
        cabecalho.add(navEsquerda, BorderLayout.WEST);
        cabecalho.add(titulo, BorderLayout.CENTER);
        cabecalho.add(navDireita, BorderLayout.EAST);

        JButton btHoje = new JButton("Hoje");
        btHoje.addActionListener(e -> selecionar(LocalDate.now()));

        add(cabecalho, BorderLayout.NORTH);
        add(grade, BorderLayout.CENTER);
        add(btHoje, BorderLayout.SOUTH);
        montarGrade();
    }

    private JButton botaoNavegacao(String texto) {
        JButton b = new JButton(texto);
        b.setMargin(new java.awt.Insets(2, 6, 2, 6));
        b.setFocusable(false);
        return b;
    }

    public void addOuvinteDia(Consumer<LocalDate> ouvinte) {
        ouvintes.add(ouvinte);
    }

    public LocalDate getDataSelecionada() {
        return selecionada;
    }

    public void selecionar(LocalDate data) {
        selecionada = data;
        mes = YearMonth.from(data);
        montarGrade();
        for (Consumer<LocalDate> o : ouvintes) {
            o.accept(data);
        }
    }

    private void mudarMes(YearMonth novo) {
        mes = novo;
        montarGrade();
    }

    private void montarGrade() {
        grade.removeAll();
        String nomeMes = mes.getMonth().getDisplayName(TextStyle.FULL, PT_BR);
        titulo.setText(nomeMes.substring(0, 1).toUpperCase() + nomeMes.substring(1) + " de " + mes.getYear());

        String[] diasSemana = {"D", "S", "T", "Q", "Q", "S", "S"};
        for (String d : diasSemana) {
            JLabel l = new JLabel(d, SwingConstants.CENTER);
            l.setFont(l.getFont().deriveFont(Font.BOLD));
            grade.add(l);
        }

        int deslocamento = mes.atDay(1).getDayOfWeek().getValue() % 7;
        int celulas = 0;
        for (int i = 0; i < deslocamento; i++) {
            grade.add(new JLabel(""));
            celulas++;
        }
        for (int dia = 1; dia <= mes.lengthOfMonth(); dia++) {
            grade.add(criarDia(mes.atDay(dia)));
            celulas++;
        }
        while (celulas < 42) {
            grade.add(new JLabel(""));
            celulas++;
        }
        grade.revalidate();
        grade.repaint();
    }

    private JLabel criarDia(LocalDate data) {
        JLabel l = new JLabel(String.valueOf(data.getDayOfMonth()), SwingConstants.CENTER);
        l.setOpaque(true);
        l.setPreferredSize(new Dimension(34, 30));
        l.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        final boolean escolhido = data.equals(selecionada);
        final boolean hoje = data.equals(LocalDate.now());
        if (escolhido) {
            l.setBackground(COR_SELECIONADO);
            l.setForeground(Color.WHITE);
            l.setFont(l.getFont().deriveFont(Font.BOLD));
        } else {
            l.setBackground(COR_DIA);
            l.setForeground(Color.BLACK);
        }
        l.setBorder(hoje ? BorderFactory.createLineBorder(COR_SELECIONADO, 1)
                         : BorderFactory.createEmptyBorder(1, 1, 1, 1));

        l.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                selecionar(data);
            }

            @Override
            public void mouseEntered(MouseEvent e) {
                if (!escolhido) {
                    l.setBackground(COR_HOVER);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                if (!escolhido) {
                    l.setBackground(COR_DIA);
                }
            }
        });
        return l;
    }
}
