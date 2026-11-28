# MyClass — Gerenciador de alunos e frequência

Trabalho final de Programação Orientada a Objetos (UFC Quixadá, Prof. Enyo Gonçalves).
Sistema em Java Swing para o professor cadastrar alunos e turmas e controlar presenças e faltas.

## Como rodar

- **Eclipse:** `File > Import > General > Existing Projects into Workspace` e escolha a pasta `myclass`.
  Depois, botão direito em `src/visao/Main.java` > `Run As > Java Application`.
- **Windows:** dois cliques em `rodar.bat` (precisa do JDK instalado).
- **Linux/Mac:** `./rodar.sh`

Primeiro acesso: na tela de login clique em **Criar conta** (nome, login, senha e confirmação).
Cada professor tem os seus próprios alunos, turmas e frequências.

## Estrutura

| Pacote | Conteúdo |
|---|---|
| `modelo` | `Pessoa` (abstrata), `Professor`, `Aluno`, `Turma`, `Aula`, `RegistroFrequencia`, `StatusPresenca` (enum), `Exportavel` (interface) |
| `excecoes` | `AlunoNaoEncontradoException`, `AlunoDuplicadoException`, `DadosInvalidosException`, `LoginDuplicadoException`, `CredenciaisInvalidasException` |
| `dados` | `BancoDados` (dados de um professor), `GerenciadorDados` (arquivo binário e CSV) |
| `sistema` | `SistemaContas` (cadastro e login de professores), `SistemaMyClass` (regras de negócio de um professor) |
| `visao` | `Main`, `TelaLogin`, `TelaCadastro`, `TelaPrincipal`, `PainelBase` (abstrata), `PainelAlunos`, `PainelTurmas`, `PainelFrequencia`, `CalendarioPanel` (calendário feito em Swing), `PainelRelatorio`, `Ui` |

## Onde está cada requisito do trabalho

| Requisito | Onde |
|---|---|
| Herança | `Pessoa` → `Professor`, `Aluno`; `PainelBase` → os 4 painéis |
| Classe abstrata | `Pessoa` (`getPapel()` abstrato), `PainelBase` (`atualizar()` abstrato) |
| Sobrescrita | `getPapel()`, `toString()`, `equals()`/`hashCode()` em `Aluno` e `Turma` |
| Sobrecarga de método | `SistemaMyClass.buscarAluno(int)` / `buscarAluno(String)`; `registrarFrequencia(Aluno,...)` / `registrarFrequencia(int,...)`; `Turma.adicionarAluno(Aluno)` / `adicionarAluno(List)` |
| Construtores | `Aluno(nome)` e `Aluno(nome, email, curso)` (sobrecarga), `Professor`, `Turma`, `Aula` |
| Encapsulamento | atributos `private` com getters/setters validados em `Pessoa`, `Aluno`, `Turma` |
| Atributo de classe | `Aluno.contadorMatricula` (static), `SistemaContas.ARQUIVO` e `SistemaMyClass.LIMITE_FALTAS` |
| Polimorfismo | `SistemaMyClass.getPessoas()` (lista de `Pessoa`), `TelaPrincipal` (vetor de `PainelBase`), `GerenciadorDados.exportarCSV` (lista de `Exportavel`) |
| Vetor ou coleções | `ArrayList` em `Turma`, `BancoDados`, `SistemaMyClass`; vetor `PainelBase[]` em `TelaPrincipal` |
| Interface gráfica | pacote `visao` (Swing: `JFrame`, `JTabbedPane`, `JTable`, `JList`, `JComboBox`) |
| Tratamento de exceção | 5 exceções próprias (checked) tratadas nas telas com `JOptionPane`; `DateTimeParseException`, `NumberFormatException` e `IOException` |
| Manipulação de arquivos | serialização em `professores.dat` e `dados_<login>.dat`, e exportação CSV (`GerenciadorDados`) |
| Interface Java | `Exportavel` (implementada por `Aluno` e `RegistroFrequencia`) |

## Como fazer a chamada (aba Frequência)

1. Clique em um dia no **calendário** (botão "Hoje" volta para a data atual).
2. Aparece o campo **Turma**: escolha a turma (o "conteúdo da aula" é opcional).
3. A lista de alunos da turma aparece. Clique em **Presente** para dar presença; clicar de novo desfaz.
   O botão **Justificar falta** marca a falta como justificada.
4. Cada clique já é gravado. Em **Finalizar chamada**, quem não recebeu presença fica com **Falta**.
   Existe também **Marcar todos presentes**. Ao abrir de novo o mesmo dia e turma, a chamada volta como foi salva.

## Regras de frequência

- Status: Presente, Falta, Falta justificada.
- Falta justificada não conta como falta no cálculo.
- Reprovado por falta: mais de 25% de faltas (constante `SistemaMyClass.LIMITE_FALTAS`).



