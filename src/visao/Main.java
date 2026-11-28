package visao;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import sistema.SistemaContas;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
            }
            new TelaLogin(new SistemaContas()).setVisible(true);
        });
    }
}
