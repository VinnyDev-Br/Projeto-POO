package visao;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.JFrame;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JTabbedPane;

import sistema.SistemaContas;
import sistema.SistemaMyClass;

public class TelaPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    public TelaPrincipal(SistemaMyClass sistema, SistemaContas contas) {
        super("MyClass - Prof. " + sistema.getProfessor().getNome());
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        PainelBase[] paineis = {
            new PainelAlunos(sistema),
            new PainelTurmas(sistema),
            new PainelFrequencia(sistema),
            new PainelRelatorio(sistema)
        };
        String[] titulos = {"Alunos", "Turmas", "Frequência", "Relatório"};

        JTabbedPane abas = new JTabbedPane();
        for (int i = 0; i < paineis.length; i++) {
            abas.addTab(titulos[i], paineis[i]);
            paineis[i].atualizar();
        }
        abas.addChangeListener(e -> ((PainelBase) abas.getSelectedComponent()).atualizar());

        JMenuItem itemSair = new JMenuItem("Sair da conta");
        itemSair.addActionListener(e -> {
            sistema.salvar();
            dispose();
            new TelaLogin(contas).setVisible(true);
        });
        JMenu menuConta = new JMenu("Conta");
        menuConta.add(itemSair);
        JMenuBar barra = new JMenuBar();
        barra.add(menuConta);
        setJMenuBar(barra);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                sistema.salvar();
            }
        });

        add(abas);
        setSize(900, 600);
        setLocationRelativeTo(null);
    }
}
