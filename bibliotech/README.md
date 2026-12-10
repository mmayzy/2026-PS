# BiblioTech

O BiblioTech é um sistema para organizar o acervo e os empréstimos da biblioteca do campus. A bibliotecária precisa controlar os livros disponíveis e saber quem está com cada exemplar, enquanto os leitores precisam consultar a disponibilidade dos livros sem precisar ir até o balcão.

## 1. O projeto

O BiblioTech é um sistema de gerenciamento de livros e empréstimos para uma biblioteca do campus.

O sistema permite cadastrar livros e leitores, consultar a disponibilidade dos livros, registrar empréstimos e registrar devoluções.

O projeto foi desenvolvido de forma iterativa e incremental, com a implementação das funcionalidades sendo realizada por etapas.

## 2. Histórias de usuário

| # | História de usuário |
|---|---|
| HU01 | Como leitor, quero consultar a disponibilidade de um livro, para saber se posso pegá-lo emprestado sem ir até o balcão. |
| HU02 | Como leitor, quero devolver um livro, para não ficar com pendência na biblioteca. |
| HU03 | Como bibliotecária, quero registrar um empréstimo, para saber quem está com cada exemplar. |
| HU04 | Como bibliotecária, quero cadastrar um livro novo, para que ele possa ser encontrado no sistema. |
| HU05 | Como bibliotecária, quero ver os empréstimos atrasados, para cobrar a devolução. |
| HU06 | Como leitor, quero reservar um livro que está emprestado, para ser o próximo a retirá-lo quando ele voltar. |

## 3. Requisitos

### 3.1 Requisitos funcionais

| # | Requisito funcional | Veio da | Situação |
|---|---|---|---|
| RF01 | O sistema deve permitir que a bibliotecária cadastre um livro no acervo. | HU04 | Implementado |
| RF02 | O sistema deve permitir que a bibliotecária cadastre um leitor. | Regra de acesso: só quem tem cadastro leva livro | Implementado |
| RF03 | O sistema deve permitir que o leitor consulte a disponibilidade de um livro. | HU01 | Implementado |
| RF04 | O sistema deve permitir que a bibliotecária registre a devolução de um livro. | HU02 | Implementado |
| RF05 | O sistema deve permitir que a bibliotecária registre um empréstimo. | HU03 | Implementado |
| RF06 | O sistema deve listar os empréstimos atrasados. | HU05 | Implementado |
| RF07 | O sistema deve calcular a data de devolução do empréstimo. | Escopo do projeto | Implementado |

### 3.2 Requisitos não funcionais

| # | Requisito não funcional |
|---|---|
| RNF01 | A consulta de disponibilidade deve responder em menos de três segundos. |
| RNF02 | Somente o perfil de bibliotecário pode alterar o acervo. |
| RNF03 | O sistema deve funcionar no navegador, tanto no computador do balcão quanto no celular do leitor. |

## 4. Diagramas

### 4.1 Diagrama de casos de uso

![Diagrama de casos de uso](diagramas/casos-de-uso.png)

### 4.2 Diagrama de classes

![Diagrama de classes](diagramas/classes.png)

### 4.3 Relacionamento entre Bibliotecário e Empréstimo

![Relacionamento entre Bibliotecário e Empréstimo](diagramas/decisao-bibliotecario-emprestimo.png)

### 4.4 Modelo de classes

~~~mermaid
classDiagram
    Usuario <|-- Leitor
    Usuario <|-- Bibliotecario

    Biblioteca "1" --> "*" Livro
    Biblioteca "1" --> "*" Leitor
    Biblioteca "1" --> "*" Emprestimo

    Emprestimo "*" --> "1" Livro
    Emprestimo "*" --> "1" Leitor
    Emprestimo "*" --> "1" Bibliotecario
~~~

## 5. Estrutura do projeto

| Arquivo | Função |
|---|---|
| `Livro.java` | Representa os livros do acervo e controla sua disponibilidade. |
| `Usuario.java` | Classe base dos usuários do sistema. |
| `Leitor.java` | Representa os leitores e controla a quantidade de livros que possuem emprestados. |
| `Bibliotecario.java` | Representa o bibliotecário do sistema. |
| `Emprestimo.java` | Representa um empréstimo, controla sua realização, devolução e calcula a data prevista de devolução. |
| `Biblioteca.java` | Mantém os livros, leitores e empréstimos e coordena as operações do sistema. |
| `TelaBiblioteca.java` | Interface gráfica do sistema. |
| `TesteEmprestimo.java` | Realiza testes das operações de empréstimo e devolução. |
| `TesteBiblioteca.java` | Realiza testes das operações da biblioteca. |
| `TesteRequisitos.java` | Verifica automaticamente os requisitos funcionais RF01 a RF05. |

## 6. Como executar

### 6.1 Compilação

Entre na pasta `bibliotech` e execute:

~~~bash
javac *.java
~~~

Se não aparecer nenhuma mensagem de erro, a compilação foi realizada corretamente.

### 6.2 Teste da Biblioteca

Execute:

~~~bash
java TesteBiblioteca
~~~

Esse teste verifica as principais operações da classe `Biblioteca`, incluindo cadastro, busca, empréstimos e devoluções.

### 6.3 Teste dos requisitos

Execute:

~~~bash
java TesteRequisitos
~~~

O teste verifica automaticamente os requisitos funcionais RF01, RF02, RF03, RF04 e RF05.

O resultado atual é:

~~~text
12 passaram, 0 falharam.
~~~

### 6.4 Interface gráfica

Execute:

~~~bash
java TelaBiblioteca
~~~

A interface gráfica permite realizar empréstimos e devoluções e atualizar a situação dos livros no acervo.

## 7. Rastreabilidade dos requisitos

| Requisito | Origem | Implementação | Verificação |
|---|---|---|---|
| RF01 | HU04 | `Biblioteca` / `Livro` | `TesteRequisitos` |
| RF02 | Regra de acesso | `Biblioteca` / `Leitor` | `TesteRequisitos` |
| RF03 | HU01 | `Biblioteca` / `Livro` | `TesteRequisitos` |
| RF04 | HU02 | `Biblioteca` / `Emprestimo` | `TesteRequisitos` |
| RF05 | HU03 | `Biblioteca` / `Emprestimo` | `TesteRequisitos` |
| RF06 | HU05 | `RelatorioDAO` / `TelaRelatorios` | `TesteRelatorios` |
| RF07 | Escopo do projeto | `Emprestimo` | Data prevista calculada para 7 dias |

## 8. Verificação dos requisitos

O arquivo `TesteRequisitos.java` realiza verificações automáticas dos requisitos funcionais RF01 a RF05.

| Requisito | Verificação |
|---|---|
| RF01 | Verifica se um livro cadastrado aparece na busca. |
| RF02 | Verifica se um leitor cadastrado aparece na busca. |
| RF03 | Verifica se um livro novo está disponível e se um título inexistente não é encontrado. |
| RF04 | Verifica se uma devolução de empréstimo ativo é aceita, se o livro volta a ficar disponível e se uma segunda devolução é recusada. |
| RF05 | Verifica se um empréstimo de livro disponível é aceito, se o livro fica indisponível, se o leitor passa a ter um livro em mãos e se empréstimos que não podem ser realizados são recusados. |
| RF07 | O `Emprestimo` calcula a data prevista de devolução como 7 dias após a data de retirada. |

### Resultado da verificação

~~~text
12 passaram, 0 falharam.
~~~

## 9. O que ainda não faz

Nesta etapa, o sistema ainda não implementa todas as funcionalidades previstas no levantamento de requisitos.

| Funcionalidade | Situação |
|---|---|
| Cadastro de livros | Implementado |
| Cadastro de leitores | Implementado |
| Consulta de disponibilidade | Implementado |
| Registro de empréstimos | Implementado |
| Registro de devoluções | Implementado |
| Cálculo da data prevista de devolução em 7 dias | Implementado |
| Listagem de empréstimos atrasados | Implementado nos relatórios |
| Reserva de livros | Ainda não implementado |
| Persistência dos dados em banco de dados | Implementada para livros, leitores e empréstimos |
| Sistema de login e autenticação de usuários | Ainda não implementado |

As funcionalidades que ainda não foram implementadas ficam registradas para possíveis evoluções futuras do sistema.

## 10. Uso de ferramentas

| Ferramenta | Utilização |
|---|---|
| Java | Desenvolvimento do sistema. |
| Visual Studio Code | Edição dos arquivos do projeto. |
| GitHub Codespaces | Ambiente de desenvolvimento. |
| Git | Controle de versão do projeto. |
| GitHub | Armazenamento e entrega do repositório. |
| draw.io | Criação dos diagramas do sistema. |
| ChatGPT | Apoio na organização das verificações dos requisitos, esclarecimento de dúvidas sobre a implementação e documentação do projeto. |

## 11. Persistência de dados

Nesta etapa, o BiblioTech utiliza um banco de dados relacional para armazenar livros, leitores e o histórico de empréstimos e devoluções. A conexão é feita por JDBC, utilizando o driver MariaDB Connector/J.

### 11.1 Banco de dados

O banco utilizado chama-se `bibliotech` e contém a tabela `livros`, com os campos:

| Campo | Descrição |
|---|---|
| `id` | Identificador do livro, gerado automaticamente |
| `titulo` | Título do livro |
| `autor` | Nome do autor |
| `ano` | Ano de publicação |

### 11.2 Arquivos da persistência

| Arquivo | Função |
|---|---|
| `Conexao.java` | Abre a conexão com o banco usando JDBC e variáveis de ambiente para as credenciais. |
| `TesteConexao.java` | Verifica se a conexão com o banco funciona. |
| `LivroDAO.java` | Implementa as operações de inserção, atualização e exclusão de livros. |
| `TesteLivroDAO.java` | Testa as operações de persistência. |

### 11.3 Segurança das credenciais

O usuário e a senha do banco são configurados pelas variáveis de ambiente `DB_USER` e `DB_PASSWORD`. As credenciais não devem ser registradas no código-fonte nem publicadas no repositório.

### 11.4 Como compilar e testar

Com o servidor do banco iniciado e as variáveis de ambiente configuradas, execute na pasta `bibliotech`:

```bash
javac -cp ".:lib/*" Conexao.java TesteConexao.java LivroDAO.java TesteLivroDAO.java
java -cp ".:lib/*" TesteConexao
java -cp ".:lib/*" TesteLivroDAO
```

### 11.5 Resultado do desafio
O desafio prático foi executado com sucesso: o livro O Pequeno Principe foi cadastrado, outro livro foi inserido, o título do primeiro foi atualizado para O Pequeno Principe - Edicao Revisada e o segundo registro foi excluído. As operações retornaram true.

O sistema ainda possui funcionalidades que podem ser desenvolvidas em etapas futuras, como a reserva de livros e a autenticação de usuários.
## Banco de dados: como recriar

A estrutura do banco está no arquivo `banco.sql`. Dentro da pasta `bibliotech`, execute:

```bash
sudo service mariadb start
sudo mariadb < banco.sql
```

O arquivo cria o banco `bibliotech` e as tabelas `livros` (incluindo a coluna `capa`), `leitores` e `emprestimos`. O usuário da aplicação e sua senha devem ser configurados separadamente pelas variáveis `DB_USER` e `DB_PASSWORD`.

## Correções da Aula 47

| Correção | Sintoma | Causa | Onde foi corrigido | Como verificar |
|---|---|---|---|---|
| P1 | Livro recuperado do banco aparecia emprestado | O construtor com ID não inicializava a disponibilidade | `Livro.java` | `TesteCorrecoes` |
| P2 | O banco recusava alterações na estrutura | O usuário da aplicação não possui permissão ALTER | `banco.sql`, executado como administrador | `DESCRIBE livros;` |
| P3 | O cadastro não compilava ou não salvava corretamente | A chamada ao DAO precisava receber título, autor e ano | `TelaCadastroLivro.java` e `TelaLivros.java` | Botão Novo livro e `TesteCorrecoes` |
| P4 | A busca confundia falha de conexão com livro inexistente | A falha de persistência precisava ser comunicada como exceção | `LivroDAO.java` e `TelaLivros.java` | Teste com o MariaDB parado |
| P5 | As operações de escrita precisavam tratar falhas de persistência | As exceções SQL devem ser encapsuladas e operações sem alterações devem retornar `false` | `LivroDAO.java` | Testes de persistência |

## Leitores (Aula 48)

O cadastro de leitores passou a morar no banco. O caminho de um leitor, da tabela até a janela:

| Camada | Arquivo | O que faz |
|---|---|---|
| tabela | `banco.sql` (tabela `leitores`) | guarda nome, matrícula (sem repetição) e limite de empréstimos |
| classe | `Leitor.java` | representa o leitor em Java, incluindo o ID gerado pelo banco |
| DAO | `LeitorDAO.java` | cadastra, busca por matrícula, lista e exclui leitores |
| regras | `ValidadorLeitor.java` | exige nome e matrícula e limita empréstimos de 1 a 5 livros |
| janela | `TelaLeitores.java` | formulário, tabela de leitores e exclusão do selecionado com confirmação |
| teste | `TesteLeitores.java` | realiza dez verificações: sete do cadastro no banco e três das regras do validador |

### Como recriar e verificar

Dentro da pasta `bibliotech`, com MariaDB iniciado e as variáveis `DB_USER` e `DB_PASSWORD` configuradas no terminal:

```bash
sudo mariadb < banco.sql
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteLeitores
java -cp ".:lib/*" TelaLeitores
```

O usuário `bibliotech` precisa ter permissões de SELECT, INSERT, UPDATE e DELETE no banco. A criação ou alteração da estrutura é executada como administrador.

### Nível B: testes das regras de validação

O `TesteLeitores` também verifica, com `try` e `catch`, as três mensagens do `ValidadorLeitor`:

- Nome em branco: `O nome é obrigatório.`
- Matrícula em branco: `A matrícula é obrigatória.`
- Limite fora de 1 a 5: `O limite deve ficar entre 1 e 5 livros.`

O teste completo realiza dez verificações: sete de persistência e três de validação. Para executar:

```bash
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteCorrecoes
java -cp ".:lib/*" TesteLeitores
```

### Nível A: exclusão pela janela

A `TelaLeitores` possui o botão **Excluir selecionado**. Para usar, selecione uma linha da tabela, clique no botão e confirme a operação. O método chama `LeitorDAO.excluirLeitor(id)`, atualiza a listagem após a exclusão e informa quando não há seleção ou quando ocorre uma falha de persistência.

Para testar a exclusão manual pela interface: selecione um leitor de teste na tabela, clique em **Excluir selecionado**, confirme e verifique que ele deixa de aparecer. O `TesteLeitores` também remove o registro temporário que cria durante a execução.

A pasta `lib/` contém o driver JDBC necessário para executar localmente e não deve ser adicionada ao commit se a orientação da atividade pede que ela fique fora do Git.

O projeto já possui relatórios e uma tela principal de entrada, implementados na Aula 50.


## Empréstimos e devoluções (Aula 49)

Os empréstimos passaram a ser persistidos no MariaDB. A tabela `emprestimos` liga livros e leitores por chaves estrangeiras e mantém as datas de retirada, prazo e devolução. Um empréstimo em aberto é aquele cuja `data_devolucao` está `NULL`; a disponibilidade do livro é consultada a partir desse histórico, sem duplicar o estado em outra coluna.

| Camada | Arquivo | Responsabilidade |
|---|---|---|
| tabela | `banco.sql` (`emprestimos`) | relaciona livro e leitor por duas chaves estrangeiras e preserva o histórico |
| regras e persistência | `EmprestimoDAO.java` | valida livro, leitor, disponibilidade e limite; registra empréstimos e devoluções |
| exceção | `EmprestimoInvalidoException.java` | informa o motivo de uma tentativa de empréstimo recusada |
| interface | `TelaEmprestimos.java` | permite emprestar, devolver e consultar os empréstimos em aberto |
| teste | `TesteEmprestimos.java` | verifica as regras e operações de persistência no MariaDB |

O prazo padrão é de sete dias (`EmprestimoDAO.PRAZO_DIAS`). A devolução preenche `data_devolucao`, sem apagar o registro, para preservar o histórico.

### Como recriar e verificar

Com MariaDB iniciado e as variáveis `DB_USER` e `DB_PASSWORD` configuradas:

```bash
sudo mariadb < banco.sql
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteEmprestimos
java -cp ".:lib/*" TelaEmprestimos
```

O usuário da aplicação precisa ter permissões de leitura e escrita nas três tabelas. A criação das tabelas é executada como administrador.

Os quatro relatórios e a tela principal foram implementados na Aula 50.


## Relatórios e tela principal (Aula 50)

O BiblioTech reúne as informações já gravadas para responder quatro perguntas da biblioteca. Os relatórios são consultas `SELECT`: não criam tabelas nem alteram os registros.

| Relatório | Consulta | O que apresenta |
|---|---|---|
| Empréstimos em aberto | `JOIN` entre empréstimos, livros e leitores | Título, leitor, retirada e data prevista |
| Situação do acervo | `LEFT JOIN` com empréstimos em aberto | Todos os livros, como disponível ou emprestado |
| Empréstimos atrasados | `JOIN` e `DATEDIFF` | Livro, leitor e quantidade de dias de atraso |
| Empréstimos por leitor | `LEFT JOIN`, `GROUP BY` e `COUNT` | Total histórico e quantidade de livros em mãos, inclusive leitores com zero |

### Arquivos da Aula 50

| Arquivo | Responsabilidade |
|---|---|
| `RelatorioDAO.java` | Executa as quatro consultas e devolve linhas genéricas para a interface. |
| `TelaRelatorios.java` | Apresenta os quatro relatórios e exporta a tabela visível para CSV. |
| `TesteRelatorios.java` | Verifica as consultas, o atraso, os leitores sem empréstimos e a preservação do histórico. |
| `TelaPrincipal.java` | Abre as janelas de livros, leitores, empréstimos e relatórios. |
| `Main.java` | Inicia a tela principal do sistema. |

### Executar o sistema

Na pasta `bibliotech`, com MariaDB ativo e as variáveis `DB_USER` e `DB_PASSWORD` configuradas:

```bash
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" Main
```

A tela principal oferece acesso às quatro áreas. Na janela **Relatórios**, escolha um dos quatro botões para atualizar a tabela.

### Testes

```bash
javac -cp ".:lib/*" *.java
java -cp ".:lib/*" TesteEmprestimos
java -cp ".:lib/*" TesteLeitores
java -cp ".:lib/*" TesteCorrecoes
java -cp ".:lib/*" TesteRequisitos
java -cp ".:lib/*" TesteRelatorios
```

O `TesteRelatorios` cria registros temporários identificados por matrículas aleatórias, verifica 11 comportamentos e remove apenas os registros que criou. Para consultar atrasos sem esperar o prazo real, o teste envelhece somente o empréstimo temporário.

### Dados de demonstração

Para que os relatórios tenham conteúdo, mantenha no banco pelo menos dois empréstimos em aberto e um devolvido. Um empréstimo atrasado pode ser criado para demonstração ajustando temporariamente `data_prevista` no MariaDB; não é necessário criar uma coluna de situação, pois o atraso é calculado a partir da data atual.

### Verificação automática no GitHub

O workflow `.github/workflows/bibliotech-tests.yml` prepara MariaDB, compila as classes e executa os testes de integração a cada alteração nos arquivos do BiblioTech. O resultado da execução fica na aba **Actions** do repositório.

### O que ainda não faz

- Reservar livros.
- Autenticar usuários e separar permissões por perfil.



### Nível A: exportação dos relatórios

Na janela **Relatórios**, primeiro escolha um dos quatro relatórios e depois clique em **Exportar CSV**. O arquivo `relatorio-bibliotech.csv` é salvo na pasta pessoal do usuário (`user.home`), fora do repositório. A primeira linha contém os títulos das colunas; as linhas seguintes contêm os registros, separados por ponto e vírgula. O conteúdo é gravado em UTF-8.
