# EducaGest — Sistema de Gestão Escolar

Sistema desktop em Java + Swing para cadastro de alunos, lançamento de notas,
controle de frequência e geração de relatórios de desempenho. Os dados são
persistidos localmente em arquivos serializados (`.ser`), sem necessidade de
internet ou banco de dados. Interface em **tema claro (branco e azul)** com
**tela de login e perfis de acesso** (Professor / Aluno) e tipografia **Inter**.

---

## Como executar

### Opção 1 — Dois cliques
Execute o arquivo **`rodar.bat`** na raiz do projeto. Ele compila e abre o app automaticamente.

### Opção 2 — Linha de comando
```bash
# Compilar
javac -encoding UTF-8 -d bin -sourcepath src src/main/Main.java

# Rodar
java -cp bin main.Main
```

### Opção 3 — Eclipse / VS Code
1. Importe o projeto: **File → Import → General → Existing Projects into Workspace**
2. Selecione a pasta do projeto (o `.classpath` já configura os pacotes automaticamente)
3. Garanta um **JDK 8 ou superior** (Project → Properties → Java Build Path)
4. Execute **`main.Main`** (botão direito → Run As → Java Application)

> **VS Code:** após importar, abra a paleta (`Ctrl+Shift+P`) e rode  
> `Java: Clean Java Language Server Workspace → Restart and Delete` caso o `Main.java`
> não seja reconhecido no classpath.

---

## Fonte Inter

A fonte **Inter** está incluída no projeto em `src/fonts/` — nenhuma instalação manual é necessária. Ela é carregada automaticamente na inicialização via `GraphicsEnvironment.registerFont`.

Caso queira instalar a fonte no sistema operacional (para outros programas também a usarem), execute **`instalar_fonte.bat`** como Administrador.

---

## Login e perfis de acesso

Ao iniciar, o sistema exibe a **TelaLogin** com dois perfis:

- **Aluno** — entra direto numa visão *somente leitura* (apenas a aba Relatórios).
- **Professor** — exige autenticação. Informe **nome, registro ou CPF** + **senha**.

> **Primeiro uso:** um professor padrão é criado automaticamente —  
> usuário **`admin`**, senha **`admin`**. Cadastre os professores reais e remova-o depois.

---

## Tema visual

### Paleta de cores

| Token | Hex | Uso |
|---|---|---|
| `PRIMARIA` | `#2F6FED` | Botões primários, links, foco |
| `SECUNDARIA` | `#0284C7` | Ações secundárias (buscar, calcular) |
| `SUCESSO` | `#16A34A` | Ações positivas (matricular) |
| `PERIGO` | `#DC2626` | Ações destrutivas (remover, apagar) |
| `ALERTA` | `#D97706` | Avisos de frequência |
| `TEXTO` | `#1E293B` | Texto principal |
| `FUNDO` | `#F4F8FD` | Fundo da aplicação |

### Convenção de botões

| Cor | Ação |
|---|---|
| Azul | Salvar / Cadastrar / Entrar |
| Vermelho | Remover / Apagar |
| Verde | Matricular |
| Turquesa | Buscar / Calcular / Ver |
| Cinza | Limpar / Cancelar / Voltar |

### Tipografia

Fonte **Inter** (Regular 13px, Bold 24px para títulos). Fallback automático para
**Segoe UI** → **SansSerif** caso a fonte não esteja disponível.

O Look and Feel cross-platform (Metal) é reconfigurado via `UIManager` para refletir
o tema em campos, tabelas, dropdowns, abas e diálogos.

---

## Estrutura de pacotes

| Pacote | Conteúdo |
|---|---|
| `model` | `Pessoa`, `Aluno`, `Professor`, `Disciplina`, `Turma`, `Avaliacao`, `Prova`, `Trabalho`, `Seminario`, `Frequencia` |
| `enums` | `StatusAluno`, `TipoAvaliacao`, `SituacaoFinal`, `Turno`, `Perfil` |
| `service` | `Repositorio`, `GestorAlunos`, `GestorAvaliacoes`, `GestorFrequencias`, `Relatorio` |
| `persistence` | `GerenciadorArquivos` (leitura/escrita dos `.ser`) |
| `ui` | `Tema`, `TelaLogin`, `MainWindow`, `PainelAlunos`, `PainelAcademico`, `PainelAvaliacoes`, `PainelFrequencia`, `PainelRelatorios` |
| `main` | `Main` (ponto de entrada) |

---

## Funcionalidades

**Alunos:** cadastrar/editar, buscar por nome ou turno, listar todos.

**Acadêmico:** cadastrar professores (com senha), disciplinas (vinculadas a professor),
turmas e matrículas de alunos.

**Avaliações:** lançar nota por aluno/disciplina/tipo (Prova, Trabalho, Seminário),
calcular média ponderada, determinar situação — Aprovado (≥ 7,0), Recuperação (5,0–6,9),
Reprovado (< 5,0).

**Frequência:** registrar presença/ausência por data, calcular percentual por disciplina,
alertar quando abaixo de 75%.

**Relatórios:** boletim individual (médias, situação, frequência), ranking da turma,
listagem de alunos em recuperação/reprovados. Exporta como `.txt`. Disponível para ambos os perfis.

**Persistência:** carrega os `.ser` ao iniciar; ao encerrar oferece salvar. Botão
"Salvar dados" disponível na barra lateral (perfil professor).

---

## Conceitos de POO demonstrados

- **Herança:** `Pessoa` (abstrata) → `Aluno`, `Professor`; `Avaliacao` (abstrata) → `Prova`, `Trabalho`, `Seminario`
- **Enumerações:** `StatusAluno`, `TipoAvaliacao`, `SituacaoFinal`, `Turno`, `Perfil`
- **Encapsulamento:** atributos `private` com getters/setters validados
- **Polimorfismo:** `calcularNota()` diferente em `Prova` (nota cheia), `Trabalho` (bônus de entrega) e `Seminario` (ajuste por tamanho do grupo)
- **Composição:** `Turma` contém `ArrayList<Aluno>`
- **Tratamento de exceções:** nota fora de 0–10, CPF inválido, telefone inválido, arquivo não encontrado

---

## Validações

- **CPF:** 11 dígitos; armazenado formatado (`000.000.000-00`)
- **Telefone:** 9 dígitos numéricos, começando com 9
- **Nota:** entre 0 e 10
- **Carga horária / peso:** valores positivos

---

## Arquivos gerados em tempo de execução

Criados automaticamente em `dados/` (ignorada pelo `.gitignore`):
`alunos.ser`, `professores.ser`, `disciplinas.ser`, `turmas.ser`,
`avaliacoes.ser`, `frequencias.ser`, `log.txt` e relatórios exportados.

---

## Fluxo sugerido de uso

1. Execute o app e entre como **Professor** (`admin` / `admin` no primeiro acesso)
2. **Acadêmico → Professores**: cadastre os professores reais com senha
3. **Acadêmico → Disciplinas**: cadastre disciplinas e associe professores
4. **Acadêmico → Turmas**: crie turmas e matricule alunos
5. **Alunos**: cadastre os alunos
6. **Avaliações**: lance notas e calcule médias
7. **Frequência**: registre presenças
8. **Relatórios**: gere boletins, rankings e exporte em `.txt`
9. Use **Trocar usuário** para voltar à tela de login
