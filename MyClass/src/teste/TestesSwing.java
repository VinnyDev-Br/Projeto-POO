package teste;

import java.awt.Component;
import java.awt.Container;
import java.awt.EventQueue;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import gui.PainelAlunos;
import gui.PainelFrequencia;
import gui.PainelNotas;
import gui.PainelRelatorio;
import persistencia.ArquivoDados;
import servico.*;

public final class TestesSwing {
    private static int verificacoes;

    private TestesSwing() {
    }

    public static void main(String[] args) throws Exception {
        Path pasta = Files.createTempDirectory("myclass-swing-");
        try (ArquivoDados arquivo = new ArquivoDados(pasta.resolve("myclass.ser"))) {
            SessaoAcademica sessao = new SessaoAcademica(arquivo.carregar(), arquivo);
            EventQueue.invokeAndWait(() -> {
                try {
                    testarPaineis(sessao, pasta);
                } catch (IOException e) {
                    throw new AssertionError(e);
                }
            });
            System.out.println("Painéis Swing: " + verificacoes + " verificações passaram.");
        } finally {
            TestesMyClass.limparPastaDeTeste(pasta);
        }
    }

    private static void testarPaineis(SessaoAcademica sessao, Path pasta) throws IOException {
        ServicoAlunos alunos = new ServicoAlunos(sessao);
        PainelRelatorio relatorio = new PainelRelatorio(alunos);
        PainelNotas notas = new PainelNotas(alunos, new ServicoNotas(sessao), relatorio::atualizar);
        PainelFrequencia chamada = new PainelFrequencia(alunos, new ServicoFrequencia(sessao), relatorio::atualizar);
        PainelAlunos cadastro = new PainelAlunos(alunos, () -> {
            notas.atualizarAlunos();
            chamada.atualizarAlunos();
            relatorio.atualizar();
        });
        verificar(!botao(notas, "Salvar notas").isEnabled(), "Notas desabilitadas sem aluno");
        verificar(!botao(chamada, "Salvar chamada").isEnabled(), "Chamada desabilitada sem aluno");
        campo(cadastro, "Nome do aluno").setText("João");
        botao(cadastro, "Cadastrar").doClick();
        verificar(tabela(cadastro).getRowCount() == 1 && tabela(relatorio).getRowCount() == 1,
                "Cadastro atualiza o relatório");
        campo(cadastro, "Nome do aluno").setText("João Lima");
        botao(cadastro, "Salvar edição").doClick();
        verificar(tabela(relatorio).getValueAt(0, 1).equals("João Lima"), "Edição pela seleção");

        campo(notas, "AV1").setText("8");
        campo(notas, "AV2").setText("6,0");
        campo(notas, "AV3").setText("7");
        botao(notas, "Salvar notas").doClick();
        verificar(tabela(relatorio).getValueAt(0, 6).equals("7,00"), "Média calculada na tela");
        verificar(tabela(relatorio).getValueAt(0, 8).equals("Em andamento"), "Sem chamadas");
        registrar(chamada, "03/11/2026", true);
        registrar(chamada, "04/11/2026", true);
        registrar(chamada, "05/11/2026", false);
        registrar(chamada, "06/11/2026", false);
        verificar(tabela(relatorio).getValueAt(0, 7).equals("50,00%"), "Duas presenças em quatro");
        verificar(tabela(relatorio).getValueAt(0, 8).equals("Reprovado"), "Situação com 50%");
        tabela(chamada).setRowSelectionInterval(2, 2);
        verificar(campo(chamada, "Data (dd/mm/aaaa)").getText().equals("05/11/2026"),
                "Selecionar histórico recupera a data");
        ((JComboBox<?>) entrada(chamada, "Registro")).setSelectedIndex(0);
        botao(chamada, "Salvar chamada").doClick();
        verificar(tabela(chamada).getRowCount() == 4, "Correção não duplica linha");
        verificar(tabela(relatorio).getValueAt(0, 7).equals("75,00%")
                && tabela(relatorio).getValueAt(0, 8).equals("Aprovado"), "Correção muda a situação");

        Path destino = pasta.resolve("relatorio.csv");
        relatorio.exportarPara(destino);
        List<String> csv = Files.readAllLines(destino, StandardCharsets.UTF_8);
        JTable tela = tabela(relatorio);
        String[] valores = new String[tela.getColumnCount()];
        for (int i = 0; i < valores.length; i++) {
            valores[i] = tela.getValueAt(0, i).toString();
        }
        verificar(csv.size() == 2 && csv.get(1).equals("\"" + String.join("\";\"", valores) + "\""),
                "Linha exportada corresponde a cada célula visível");
        campo(notas, "AV1").setText("");
        botao(notas, "Salvar notas").doClick();
        verificar(tela.getValueAt(0, 6).equals("—") && tela.getValueAt(0, 8).equals("Em andamento"),
                "Remover a AV1 deixa a média pendente");
    }

    private static void registrar(PainelFrequencia painel, String data, boolean presente) {
        campo(painel, "Data (dd/mm/aaaa)").setText(data);
        ((JComboBox<?>) entrada(painel, "Registro")).setSelectedIndex(presente ? 0 : 1);
        botao(painel, "Salvar chamada").doClick();
    }

    // Os testes usam os rótulos e os botões reais do Swing na thread de eventos.
    private static ArrayList<Component> componentes(Container pai) {
        ArrayList<Component> lista = new ArrayList<>();
        for (Component item : pai.getComponents()) {
            lista.add(item);
            if (item instanceof Container) {
                lista.addAll(componentes((Container) item));
            }
        }
        return lista;
    }

    private static Component entrada(Container painel, String texto) {
        for (Component item : componentes(painel)) {
            if (item instanceof JLabel && texto.equals(((JLabel) item).getText())) {
                return ((JLabel) item).getLabelFor();
            }
        }
        throw new AssertionError("Rótulo ausente: " + texto);
    }

    private static JTextField campo(Container painel, String texto) {
        return (JTextField) entrada(painel, texto);
    }

    private static JButton botao(Container painel, String texto) {
        for (Component item : componentes(painel)) {
            if (item instanceof JButton && texto.equals(((JButton) item).getText())) {
                return (JButton) item;
            }
        }
        throw new AssertionError("Botão ausente: " + texto);
    }

    private static JTable tabela(Container painel) {
        for (Component item : componentes(painel)) {
            if (item instanceof JTable) {
                return (JTable) item;
            }
        }
        throw new AssertionError("Tabela ausente");
    }

    private static void verificar(boolean condicao, String caso) {
        if (!condicao) {
            throw new AssertionError(caso);
        }
        verificacoes++;
    }
}
