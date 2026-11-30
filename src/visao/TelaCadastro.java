package visao;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import excecoes.DadosInvalidosException;
import excecoes.LoginDuplicadoException;
import sistema.SistemaContas;

public class TelaCadastro extends JDialog {
    private static final long serialVersionUID = 1L;

    private final SistemaContas contas;
    private final JTextField campoNome = new JTextField(18);
    private final JTextField campoEmail = new JTextField(18);
    private final JTextField campoLogin = new JTextField(18);
    private final JPasswordField campoSenha = new JPasswordField(18);
    private final JPasswordField campoConfirmar = new JPasswordField(18);
    private String loginCriado = null;

    public TelaCadastro(JFrame pai, SistemaContas contas) {
        super(pai, "MyClass - Criar conta", true);
        this.contas = contas;
        montarTela();
    }

    private void montarTela() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel form = new JPanel(new GridBagLayout());
        Ui.linha(form, 0, "Nome:", campoNome);
        Ui.linha(form, 1, "E-mail:", campoEmail);
        Ui.linha(form, 2, "Login:", campoLogin);
        Ui.linha(form, 3, "Senha:", campoSenha);
        Ui.linha(form, 4, "Confirmar senha:", campoConfirmar);

        JLabel regras = new JLabel("<html><i>Login: 3 a 20 letras, números ou _ &nbsp;|&nbsp; Senha: mínimo 4 caracteres</i></html>");

        JButton btCriar = new JButton("Criar conta");
        JButton btCancelar = new JButton("Cancelar");
        btCriar.addActionListener(e -> criar());
        btCancelar.addActionListener(e -> dispose());
        getRootPane().setDefaultButton(btCriar);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(btCancelar);
        botoes.add(btCriar);

        JPanel raiz = new JPanel(new BorderLayout(0, 10));
        raiz.setBorder(BorderFactory.createEmptyBorder(16, 20, 12, 20));
        raiz.add(form, BorderLayout.NORTH);
        raiz.add(regras, BorderLayout.CENTER);
        raiz.add(botoes, BorderLayout.SOUTH);

        setContentPane(raiz);
        pack();
        setLocationRelativeTo(getOwner());
    }

    private void criar() {
        String senha = new String(campoSenha.getPassword());
        String confirmacao = new String(campoConfirmar.getPassword());
        if (!senha.equals(confirmacao)) {
            Ui.erro(this, "As senhas não conferem.");
            campoConfirmar.setText("");
            return;
        }
        try {
            loginCriado = contas.cadastrar(
                    campoNome.getText(),
                    campoEmail.getText(),
                    campoLogin.getText(),
                    senha).getLogin();
            Ui.aviso(this, "Conta criada! Entre com o login \"" + loginCriado + "\".");
            dispose();
        } catch (DadosInvalidosException | LoginDuplicadoException e) {
            Ui.erro(this, e.getMessage());
        }
    }

    public String getLoginCriado() {
        return loginCriado;
    }
}
