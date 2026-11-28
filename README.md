### `README.md`

Instruções incluídas na raiz do projeto para importar, executar e repetir os testes no Eclipse.

````markdown
# MyClass

Diário de classe para um professor. Projeto Java do Eclipse com Swing, configuração de código-fonte Java 8 e codificação UTF-8. O cadastro inicia vazio.

## Importar e executar

1. Abra o Eclipse IDE com suporte a Java e um JDK configurado no ambiente.
2. Em **File → Import… → General → Existing Projects into Workspace**, clique em **Next**.
3. Marque **Select archive file**, escolha **MyClass.zip**, confira se **MyClass** está selecionado e clique em **Finish**. O próprio Eclipse abre o ZIP.
4. No Package Explorer, abra **MyClass → src → gui → Main.java**. Clique com o botão direito em **Main.java → Run As → Java Application**.
5. Na aba **Alunos**, preencha nome e turma e clique em **Cadastrar**. A matrícula aparece na tabela e a seleção fica disponível nas abas **Notas** e **Frequência**.

## Operar o diário

- **Alunos** permite cadastrar, listar, pesquisar, editar e excluir. Selecione uma linha para editar. Use **Novo aluno** para iniciar outro cadastro. A exclusão pede confirmação e inclui as notas e chamadas daquela matrícula.
- **Notas** aceita vírgula ou ponto decimal. Use **Salvar notas** após editar AV1, AV2 e AV3. Um campo vazio indica avaliação pendente. Zero é uma nota válida.
- **Frequência** aceita uma data no formato **dd/mm/aaaa**. Data vazia usa hoje. Selecione uma linha do histórico para corrigir o registro e salve. Uma falta justificada continua sendo falta.
- **Relatório** mostra uma linha por matrícula. **Exportar CSV** grava as mesmas colunas e linhas em UTF-8, com ponto e vírgula como separador. **Consulta → Participantes** exibe o papel de cada pessoa.

## Regras

A média é a soma de AV1, AV2 e AV3 dividida por 3. A frequência é 100 vezes o número de presenças dividido pelo total de datas registradas para aquele aluno. A situação usa os valores antes do arredondamento de exibição.

| Condição | Situação |
|---|---|
| Alguma nota pendente ou nenhuma chamada | Em andamento |
| Com dados completos, a frequência é menor que 75% ou a média é menor que 5 | Reprovado |
| Frequência de pelo menos 75% e média igual ou superior a 5 e inferior a 7 | Em recuperação |
| Frequência de pelo menos 75% e média de pelo menos 7 | Aprovado |

## Arquivos e testes

O professor local tem acesso direto ao diário. O programa carrega o cadastro ao abrir e o salva a cada alteração confirmada. O rodapé da janela mostra o caminho do arquivo **myclass.ser**, dentro de **MyClass** na pasta pessoal do usuário. A trava de uso evita que duas instâncias gravem o mesmo cadastro ao mesmo tempo.

Em **src/teste**, execute **TestesMyClass.java** e **TestesSwing.java** com **Run As → Java Application**. Cada classe imprime no Console o total de verificações aprovadas e usa uma pasta temporária própria. Os testes Swing acionam botões, campos e tabelas na thread de eventos.

## Módulos da equipe

| Módulo | Classes para começar a leitura |
|---|---|
| Alunos e cadastro local | Pessoa, Aluno, DadosAcademicos, ServicoAlunos, ArquivoDados e PainelAlunos |
| Notas e boletim | Calculavel, Boletim, ServicoNotas, PainelNotas e o método Aluno.getSituacao() |
| Frequência e exportação | RegistroFrequencia, FichaFrequencia, ServicoFrequencia, PainelFrequencia, PainelRelatorio e ExportadorCsv |

A janela principal monta os três serviços com a mesma sessão. RelatorioAcademico fornece os valores formatados consumidos pela tela de relatório e pela exportação.
````

<a id="rastreio-d"></a>

### Rastreabilidade ao fim da etapa D

A suíte de modelo, serviços e arquivos e a suíte de painéis Swing foram executadas com sucesso. Reabertura em outra JVM também foi verificada com exclusão prévia da última matrícula.

| Nº | Requisito | Estado | Classe e método ou trabalho previsto |
|---|---|---|---|
| 1 | Herança | Atendido | Aluno e Professor estendem Pessoa. |
| 2 | Classe e método abstratos | Atendido | Pessoa e Pessoa.getPapel(). |
| 3 | Sobrescrita | Atendido | Aluno.toString(), equals(), hashCode() e getPapel(). Professor.getPapel() também sobrescreve a declaração abstrata. |
| 4 | Sobrecarga de métodos | Atendido | ServicoAlunos.buscarAluno(int), buscarAluno(String) e buscarAluno(String, String). FichaFrequencia.registrarFrequencia(boolean), registrarFrequencia(boolean, LocalDate) e registrarFrequencia(boolean, LocalDate, String). |
| 5 | Construtores | Atendido | Professor(), Professor(String) e Professor(String, String). Aluno(String) e Aluno(String, String). |
| 6 | Encapsulamento e validação | Atendido | Pessoa.setNome(), Boletim.setNota() e FichaFrequencia.setPercentual(). A matrícula é final e o percentual é atualizado dentro da ficha. |
| 7 | Atributo de classe | Atendido | Aluno.proximaMatricula e Aluno(String, String). DadosAcademicos.guardar() conserva a próxima matrícula e restaurarContador() retoma a sequência. |
| 8 | Polimorfismo | Atendido | ServicoAlunos.listarParticipantes() devolve ArrayList&lt;Pessoa&gt;. TelaPrincipal.mostrarParticipantes() chama pessoa.getPapel() para professor e alunos. |
| 9 | Vetor e coleções | Atendido | Boletim.notas é um vetor. DadosAcademicos.guardar()/consultar() usam HashMap&lt;Integer, Aluno&gt;. FichaFrequencia.getRegistros() devolve um ArrayList. |
| 10 | Interface gráfica Swing | Atendido | Main.main(), TelaPrincipal e seu menu(), TelaUtil.tabela()/avisar(), os quatro painéis e seus botões de ação. |
| 11 | Exceções personalizadas e tratamento | Atendido | SessaoAcademica.buscar() e Boletim.setNota() lançam as exceções. ArquivoDados.carregar()/salvar() tratam E/S. PainelAlunos.buscar() e PainelNotas.salvar() apresentam as mensagens. |
| 12 | Manipulação de arquivos | Atendido | ArquivoDados.carregar()/salvar(), Main.main() na abertura e SessaoAcademica.confirmar() em cada alteração. PainelRelatorio.exportarPara() chama ExportadorCsv.exportar(). |
| 13 | Interface Java — extra | Atendido | Boletim implements Calculavel implementa calcularMedia(). ArquivoDados implementa o contrato adicional GravadorDados.salvar(). |