package visao;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import sistema.SistemaMyClass;

public abstract class PainelBase extends JPanel {
    private static final long serialVersionUID = 1L;

    protected final SistemaMyClass sistema;

    protected PainelBase(SistemaMyClass sistema) {
        super(new BorderLayout(8, 8));
        this.sistema = sistema;
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    public abstract void atualizar();
}
