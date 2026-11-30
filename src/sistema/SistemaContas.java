package sistema;

import java.util.ArrayList;

import dados.GerenciadorDados;
import excecoes.CredenciaisInvalidasException;
import excecoes.DadosInvalidosException;
import excecoes.LoginDuplicadoException;
import modelo.Professor;

public class SistemaContas {
    public static final String ARQUIVO = "professores.dat";

    private ArrayList<Professor> professores;

    @SuppressWarnings("unchecked")
    public SistemaContas() {
        Object lido = GerenciadorDados.carregarObjeto(ARQUIVO);
        professores = (lido instanceof ArrayList) ? (ArrayList<Professor>) lido : new ArrayList<>();
    }

    public int totalContas() {
        return professores.size();
    }

    public Professor cadastrar(String nome, String email, String login, String senha)
            throws DadosInvalidosException, LoginDuplicadoException {
        String l = (login == null) ? "" : login.trim().toLowerCase();
        if (!l.matches("[a-z0-9_]{3,20}")) {
            throw new DadosInvalidosException(
                    "O login deve ter de 3 a 20 caracteres, apenas letras, números ou \"_\" (sem espaços).");
        }
        if (senha == null || senha.length() < 4) {
            throw new DadosInvalidosException("A senha deve ter pelo menos 4 caracteres.");
        }
        if (buscar(l) != null) {
            throw new LoginDuplicadoException("O login \"" + l + "\" já está em uso.");
        }
        Professor p;
        try {
            p = new Professor(nome, email, l, senha);
        } catch (IllegalArgumentException e) {
            throw new DadosInvalidosException(e.getMessage());
        }
        professores.add(p);
        GerenciadorDados.salvarObjeto(professores, ARQUIVO);
        return p;
    }

    public Professor entrar(String login, String senha) throws CredenciaisInvalidasException {
        String l = (login == null) ? "" : login.trim().toLowerCase();
        Professor p = buscar(l);
        if (p == null || !p.autenticar(l, senha)) {
            throw new CredenciaisInvalidasException("Login ou senha incorretos.");
        }
        return p;
    }

    private Professor buscar(String loginMinusculo) {
        for (Professor p : professores) {
            if (p.getLogin().equals(loginMinusculo)) {
                return p;
            }
        }
        return null;
    }
}
