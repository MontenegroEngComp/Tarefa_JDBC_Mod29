# Cadastro de Clientes e Produtos com JDBC e PostgreSQL

Atividade do curso Desenvolvedor Back-End Java (EBAC), Módulo 29: o cadastro de clientes e produtos gravado em um banco de dados PostgreSQL, com JDBC, DAO e testes em JUnit 4.

**Autora:** Clarisse Montenegro

## Objetivo

1. Criar do zero o projeto da aula, com a tabela, o DAO e os testes de cliente.
2. Criar os métodos que faltavam: buscar todos e atualizar.
3. Criar a tabela, o DAO e os testes de produto.

O projeto não tem um programa para executar: o resultado são as classes, o script do banco e os testes.

## Como funciona

```mermaid
flowchart LR
    T[ClienteTest] --> D[ClienteDAO]
    D --> F[ConnectionFactory]
    F --> J[Driver do PostgreSQL]
    J --> B[(vendas_online_2)]
```

| Parte | Responsabilidade |
|---|---|
| `domain` | As classes `Cliente` e `Produto` |
| `dao` | Transformar cada operação em um comando SQL e cada linha do banco em um objeto |
| `dao.jdbc` | Abrir a conexão com o banco |
| `banco.sql` | Criar as tabelas, as sequences e o usuário do projeto |

[ClienteDAO](src/main/java/br/com/cmontenegro/dao/ClienteDAO.java) e [ProdutoDAO](src/main/java/br/com/cmontenegro/dao/ProdutoDAO.java) têm as mesmas cinco operações:

| Método | Comando SQL | Retorno |
|---|---|---|
| `cadastrar` | `INSERT`, com o id gerado pela sequence | Quantidade de linhas gravadas |
| `atualizar` | `UPDATE ... WHERE ID = ?` | Quantidade de linhas alteradas |
| `buscar` | `SELECT ... WHERE CODIGO = ?` | O objeto, ou `null` se o código não existir |
| `buscarTodos` | `SELECT ... ORDER BY ID` | Uma lista, vazia se não houver registros |
| `excluir` | `DELETE ... WHERE CODIGO = ?` | Quantidade de linhas apagadas |

Este é o `excluir` de cliente completo:

```java
String sql = "DELETE FROM TB_CLIENTE_2 WHERE CODIGO = ?";
try (Connection connection = ConnectionFactory.getConnection();
        PreparedStatement stm = connection.prepareStatement(sql)) {
    stm.setString(1, cliente.getCodigo());
    return stm.executeUpdate();
}
```

O `?` é preenchido pelo `PreparedStatement`, que trata o valor só como texto. Assim, um nome como `D'Ávila` não quebra o comando e ninguém consegue enviar SQL dentro de um campo.

### Por que atualizar usa o id

O código pode mudar, e o id não. Se o `UPDATE` procurasse pelo código, trocar o código de 10 para 20 não encontraria nenhuma linha, porque o 20 ainda não existe no banco. Por isso, primeiro se busca o cliente e depois se altera o objeto que veio do banco, que já tem o id.

## O banco de dados

| Tabela | Colunas | Regras |
|---|---|---|
| `tb_cliente_2` | `id`, `nome`, `codigo` | Código único |
| `tb_produto_2` | `id`, `codigo`, `nome`, `valor` | Código único e valor maior que zero |

O projeto entra no banco com o usuário `ebac`, criado pelo script. Ele só pode consultar, gravar, alterar e apagar registros dessas duas tabelas. A senha dele está no código porque só serve para este exercício, em um banco local. A senha do `postgres`, o administrador, não é usada nem deve ser escrita no projeto.

## Os testes

> **Atenção:** antes de cada teste, todos os registros de `tb_cliente_2` e `tb_produto_2` são apagados. Use um banco só para os testes.

São 17, executados no banco de verdade:

| Classe | Testes | O que verifica |
|---|---|---|
| [ClienteTest](src/test/java/br/com/cmontenegro/ClienteTest.java) | 8 | As cinco operações, o código inexistente, o código repetido, a alteração sem id e um nome com acento e apóstrofo |
| [ProdutoTest](src/test/java/br/com/cmontenegro/ProdutoTest.java) | 8 | As cinco operações, o código inexistente, o código repetido, a alteração sem id e o valor zero |
| [ConnectionFactoryTest](src/test/java/br/com/cmontenegro/ConnectionFactoryTest.java) | 1 | Fechar uma conexão não fecha a outra |

### Os testes encontram erros?

Para conferir, alterei o código de propósito e desfiz cada alteração depois:

| Alteração | Teste que falha |
|---|---|
| `UPDATE` de cliente alcançando todas as linhas | `atualizarTest` |
| `DELETE` de produto alcançando todas as linhas | `excluirTest` |
| `UPDATE` de produto sem alterar o valor | `atualizarTest` |

## Melhorias aplicadas

Em relação à proposta da atividade e ao exemplo da aula:

| Melhoria | Antes | Agora |
|---|---|---|
| Conexão | Uma única, compartilhada: fechar em um lugar fechava para todos | Uma nova por operação |
| Fechamento dos recursos | Um método `fechar` repetido nos DAOs, chamado no `finally` | `try-with-resources`, que fecha tudo sozinho, mesmo com erro |
| Endereço e usuário do banco | Só podiam ser trocados alterando o código | Podem vir de variáveis de ambiente |
| Atualizar um objeto sem id | `NullPointerException`, sem explicação | `IllegalArgumentException`, dizendo o que fazer |
| Regras do banco | Não eram testadas | Há testes para o código repetido e o valor zero |

## Ambiente

| Item | Versão |
|---|---|
| Java (JDK) | 11 ou superior |
| JDK usado nos testes | 21.0.13, com o código compilado também em modo de compatibilidade com o Java 11 (`--release 11`) |
| PostgreSQL | 19 |
| Driver JDBC do PostgreSQL | 42.7.15 |
| JUnit | 4.13.2 |
| Hamcrest Core | 1.3, exigido pelo JUnit 4 |

O driver e as bibliotecas de teste já estão na pasta `lib/`.

## Instalação

```powershell
git clone https://github.com/MontenegroEngComp/Tarefa_JDBC_Mod29.git
cd Tarefa_JDBC_Mod29
```

### Preparar o banco, uma única vez

1. No pgAdmin, clique com o botão direito em **Databases > Create > Database...**, escreva `vendas_online_2` em **Database** e clique em **Save**.
2. Clique no banco `vendas_online_2` e abra **Tools > Query Tool**.
3. Cole todo o conteúdo de [banco.sql](banco.sql) e clique em **Execute script** (▶).

### Usar outro banco

O padrão é `localhost`, porta `5432`, usuário `ebac`. Para mudar, defina as variáveis antes de rodar os testes:

| Variável | Valor padrão |
|---|---|
| `BANCO_URL` | `jdbc:postgresql://localhost:5432/vendas_online_2` |
| `BANCO_USUARIO` | `ebac` |
| `BANCO_SENHA` | `ebac` |

## Como rodar os testes

**No VS Code**, com a extensão Extension Pack for Java: abra a pasta do projeto, clique na aba **Testing** (ícone de béquer) e execute todos os testes. As pastas e as bibliotecas já estão configuradas em `.vscode/settings.json`.

**No terminal**, na raiz do projeto:

```powershell
javac -encoding UTF-8 -cp "lib/*" -d out -sourcepath "src/main/java;src/test/java" src/test/java/br/com/cmontenegro/ClienteTest.java src/test/java/br/com/cmontenegro/ProdutoTest.java src/test/java/br/com/cmontenegro/ConnectionFactoryTest.java
java -cp "out;lib/*" org.junit.runner.JUnitCore br.com.cmontenegro.ClienteTest br.com.cmontenegro.ProdutoTest br.com.cmontenegro.ConnectionFactoryTest
```

No Linux ou no macOS, troque `;` por `:` nos dois comandos. O resultado esperado termina com:

```text
OK (17 tests)
```

### Se algo der errado

| Mensagem | O que verificar |
|---|---|
| `database "vendas_online_2" does not exist` | O banco ainda não foi criado |
| `password authentication failed for user "ebac"` | O `banco.sql` ainda não foi executado |
| `relation "tb_cliente_2" does not exist` | O script foi executado em outro banco |
| `Connection refused` | O PostgreSQL está parado ou usa outra porta |

As mensagens podem aparecer em português, conforme o idioma do PostgreSQL.

## Organização do código

```text
banco.sql                   tabelas, sequences e usuário do projeto
lib/                        driver do PostgreSQL, JUnit e Hamcrest
src/main/java/br/com/cmontenegro/
├── dao/                    a interface e o DAO de cliente e produto
│   └── jdbc/               ConnectionFactory
└── domain/                 Cliente e Produto
src/test/java/br/com/cmontenegro/
└── ClienteTest, ProdutoTest e ConnectionFactoryTest
```

## Limites do projeto

- Cada operação abre e fecha uma conexão. Em um sistema com muitos usuários, o comum é usar um conjunto de conexões já abertas (pool).
- `ClienteDAO` e `ProdutoDAO` são parecidos. Eles poderiam ser unidos em um DAO genérico, como o do Módulo 25.
- A sequence não volta para 1 quando os registros são apagados, então os ids continuam crescendo a cada execução dos testes.
