package servico;

import java.io.IOException;
import modelo.DadosAcademicos;

// O serviço conhece o contrato de gravação. O formato .ser fica na persistência.
public interface GravadorDados {
    void salvar(DadosAcademicos dados) throws IOException;
}
