package visao;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import excecoes.CredenciaisInvalidasException;
import modelo.Professor;
import sistema.SistemaContas;
import sistema.SistemaMyClass;

public class TelaLogin extends JFrame {
    private static final long serialVersionUID = 1L;

    private final SistemaContas contas;
    private final JTextField campoLogin = new JTextField(15);
    private final JPasswordField campoSenha = new JPasswordField(15);

    public TelaLogin(SistemaContas contas) {
        super("MyClass - Login");
        this.contas = contas;
        montarTela();
    }

    private void montarTela() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel titulo = new JLabel("MyClass", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 28f));
        JLabel subtitulo = new JLabel("Gerenciador de alunos e frequência", SwingConstants.CENTER);
        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.add(titulo, BorderLayout.CENTER);
        cabecalho.add(subtitulo, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        Ui.linha(form, 0, "Login:", campoLogin);
        Ui.linha(form, 1, "Senha:", campoSenha);

        JButton btEntrar = new JButton("Entrar");
        btEntrar.addActionListener(e -> entrar());
        getRootPane().setDefaultButton(btEntrar);

        JButton btCriarConta = new JButton("Criar conta");
        btCriarConta.addActionListener(e -> abrirCadastro());

        JPanel botoes = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        botoes.add(btCriarConta);
        botoes.add(btEntrar);

        JLabel dica = new JLabel(contas.totalContas() == 0
                ? "Primeiro acesso? Clique em \"Criar conta\"."
                : "Novo por aqui? Clique em \"Criar conta\".", SwingConstants.CENTER);
        dica.setFont(dica.getFont().deriveFont(Font.ITALIC, 11f));

        JPanel rodape = new JPanel(new BorderLayout(0, 6));
        rodape.add(botoes, BorderLayout.CENTER);
        rodape.add(dica, BorderLayout.SOUTH);

        JPanel raiz = new JPanel(new BorderLayout(0, 14));
        raiz.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        raiz.add(cabecalho, BorderLayout.NORTH);
        raiz.add(form, BorderLayout.CENTER);
        raiz.add(rodape, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(null);
    }

    private void abrirCadastro() {
        TelaCadastro cadastro = new TelaCadastro(this, contas);
        cadastro.setVisible(true);
        if (cadastro.getLoginCriado() != null) {
            campoLogin.setText(cadastro.getLoginCriado());
            campoSenha.setText("");
            campoSenha.requestFocusInWindow();
        }
    }

    private void entrar() {
        try {
            Professor professor = contas.entrar(campoLogin.getText(), new String(campoSenha.getPassword()));
            dispose();
            new TelaPrincipal(new SistemaMyClass(professor), contas).setVisible(true);
        } catch (CredenciaisInvalidasException e) {
            Ui.erro(this, e.getMessage());
            campoSenha.setText("");
        }
    }
}
