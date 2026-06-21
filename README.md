# EducaGest — Sistema de Gestão Escolar

Sistema desktop em Java + Swing para cadastro de alunos, lançamento de notas,
controle de frequência e geração de relatórios de desempenho. Os dados são
persistidos localmente em arquivos serializados (`.ser`), sem necessidade de
internet ou banco de dados. Interface em **tema claro (branco e azul claro)** com
**tela de login e perfis de acesso** (Professor / Aluno).

## Como importar no Eclipse

1. **File → Import → General → Existing Projects into Workspace** (ou simplesmente
   crie um novo *Java Project* e copie a pasta `src` para dentro dele).
2. Selecione a pasta do projeto. O Eclipse reconhecerá os pacotes em `src`.
3. Garanta um **JDK 8 ou superior** configurado (Project → Properties → Java Build Path).
4. Execute a classe **`main.Main`** (botão direito → Run As → Java Application).

> Alternativa por linha de comando:
> ```
> javac -encoding UTF-8 -d bin $(find src -name "*.java")
> java -cp bin main.Main
> ```

## Login e perfis de acesso

Ao iniciar, o sistema exibe a **TelaLogin** com dois perfis:

- **Aluno** — entra direto numa visão *somente leitura* (apenas a aba Relatórios;
  cadastros e lançamentos ficam ocultos).
- **Professor** — exige autenticação. Informe **nome, registro ou CPF** + **senha**.
  As credenciais são validadas contra os professores cadastrados no repositório.

> **Primeiro uso:** no primeiro acesso, o sistema cria automaticamente um
> professor administrador padrão — usuário **`admin`** e senha **`admin`** —
> para que você consiga entrar como Professor e cadastrar os demais. Depois de
> criar os professores reais, você pode removê-lo ou trocar a senha.

## Estrutura de pacotes

| Pacote        | Conteúdo |
|---------------|----------|
| `model`       | `Pessoa`, `Aluno`, `Professor`, `Disciplina`, `Turma`, `Avaliacao`, `Prova`, `Trabalho`, `Seminario`, `Frequencia` |
| `enums`       | `StatusAluno`, `TipoAvaliacao`, `SituacaoFinal`, `Turno`, `Perfil` |
| `service`     | `Repositorio`, `GestorAlunos`, `GestorAvaliacoes`, `GestorFrequencias`, `Relatorio` |
| `persistence` | `GerenciadorArquivos` (leitura/escrita dos `.ser`) |
| `ui`          | `Tema`, `TelaLogin`, `MainWindow`, `PainelAlunos`, `PainelAcademico`, `PainelAvaliacoes`, `PainelFrequencia`, `PainelRelatorios` |
| `main`        | `Main` (ponto de entrada) |

## Conceitos de POO demonstrados

- **Herança:** `Pessoa` (abstrata) → `Aluno`, `Professor`; `Avaliacao` (abstrata) → `Prova`, `Trabalho`, `Seminario`.
- **Enumerações:** `StatusAluno`, `TipoAvaliacao`, `SituacaoFinal`, `Turno`, `Perfil`.
- **Encapsulamento:** todos os atributos são `private`, com getters/setters validados.
- **Polimorfismo:** `calcularNota()` se comporta de forma diferente em `Prova` (nota cheia), `Trabalho` (bônus de entrega) e `Seminario` (ajuste por tamanho do grupo).
- **Composição:** uma `Turma` contém um `ArrayList<Aluno>`; um `Aluno` compõe uma `Turma`.
- **try-catch:** nota fora de 0–10, CPF em formato inválido, telefone fora de 9 dígitos, arquivo não encontrado.
- **Strings:** `toUpperCase()`, `trim()`, `contains()`, `replaceAll()` na busca, autenticação e validações.

## Validações de dados

- **CPF:** exatamente 11 dígitos; armazenado formatado (`000.000.000-00`).
- **Telefone:** exatamente **9 dígitos numéricos** (máscara é removida automaticamente);
  validação centralizada em `Pessoa.setTelefone`, valendo para alunos e professores.
- **Nota:** entre 0 e 10. **Carga horária / peso:** positivos.

## Tema visual (Light Mode)

Paleta clara definida em `ui.Tema`: fundo `#F4F8FD`, superfícies brancas `#FFFFFF`/`#E9F2FC`,
cor primária azul `#2F6FED`, secundária azul `#0284C7`, texto `#1E293B`. O Look and Feel
cross-platform (Metal) é reconfigurado via `UIManager` para refletir o tema claro em
campos, tabelas, dropdowns, abas e diálogos.

## Funcionalidades

**Cadastro:** cadastrar/editar alunos, buscar por nome ou matrícula, listar por turma,
cadastrar disciplina associando professor, cadastrar professor **com senha**,
criar turmas e matricular alunos.

**Avaliações:** lançar nota por aluno/disciplina/tipo, calcular média ponderada,
determinar situação — Aprovado (≥ 7.0), Recuperação (5.0–6.9), Reprovado (< 5.0).

**Frequência:** registrar presença/ausência por data, calcular percentual por
disciplina, alertar quando a frequência fica abaixo de 75%.

**Relatórios:** boletim individual (médias, situação, frequência), ranking da turma
por média, listagem de alunos em recuperação ou reprovados. Disponível para ambos os perfis.

**Persistência:** ao iniciar, carrega os `.ser` existentes; ao encerrar (perfil professor),
oferece salvar. Há também botão "Salvar dados" na barra lateral.

## Funcionalidades extras (bônus)

- **Login simples** (usuário + senha) com credenciais nos próprios dados serializados.
- Exportação de relatório/boletim como arquivo `.txt` formatado.
- Histórico de operações (log em `dados/log.txt`).
- Busca por múltiplos critérios (nome **E** turno).

## Arquivos gerados em tempo de execução

Criados automaticamente numa pasta `dados/` ao lado do executável:
`alunos.ser`, `professores.ser`, `disciplinas.ser`, `turmas.ser`,
`avaliacoes.ser`, `frequencias.ser`, `log.txt` e os relatórios exportados.

## Fluxo sugerido de uso

1. Entre como **Professor** (autenticando) ou cadastre o primeiro professor.
2. Aba **Acadêmico → Professores**: cadastre um professor (com senha).
3. Aba **Acadêmico → Disciplinas**: cadastre a disciplina e associe o professor.
4. Aba **Acadêmico → Turmas**: crie a turma e matricule alunos.
5. Aba **Alunos**: cadastre os alunos (telefone com 9 dígitos).
6. Aba **Avaliações**: lance notas e calcule médias.
7. Aba **Frequência**: registre presenças.
8. Aba **Relatórios**: gere boletins e rankings, e exporte em `.txt`.
9. Use **Trocar usuário** para voltar à tela de login.
