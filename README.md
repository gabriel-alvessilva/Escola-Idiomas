# Firelink - Escola de Idiomas

**Autor:** Gabriel Alves da Silva

Projeto desenvolvido para a disciplina de Programação Orientada a Objetos (POO).

Aplicação de console em Java com CRUD completo de **Professor (1) : Turma (N)**, persistência em **MySQL** via JDBC e integração com a API pública **ViaCEP**, que preenche o endereço do professor a partir do CEP.

## Funcionalidades

- **Professores:** cadastrar, listar, buscar por ID (mostra as turmas dele), atualizar e excluir.
- **Turmas:** cadastrar (presencial ou online), listar, listar por professor, atualizar e excluir.
- **Validações:** campos obrigatórios, CPF (com dígitos verificadores e duplicidade), e-mail, telefone, CEP, UF, link, capacidade e valores.
- **API externa (ViaCEP):** digita o CEP e rua, bairro, cidade e UF são preenchidos. Se a rede falhar, o programa tenta até 3 vezes e, se ainda assim não conseguir, pede o endereço manualmente.
- **Backup:** exporta professores e turmas para `backup/escola.ser` (serialização) e lê de volta.
- O banco e as tabelas são **criados automaticamente** na primeira execução.

## Dependências necessárias

| Item | Versão |
|---|---|
| JDK | 21 |
| Maven | 3.9 ou superior |
| MySQL Server | 8.x, com o usuário `root` sem senha |
| mysql-connector-j | 9.1.0 (baixado pelo Maven, já está no `pom.xml`) |
| Internet | necessária para o Maven e para a ViaCEP |

## Instalação e execução

### Instalação

Instale o que ainda não tiver:

- JDK 21: `adoptium.net`
- Maven 3.9 ou superior: `maven.apache.org/download.cgi`
- MySQL 8.x: `dev.mysql.com/downloads/mysql`, com o usuário `root` **sem senha**
- macOS (Homebrew): `brew install openjdk@21 maven mysql` e depois `brew services start mysql`

Depois, baixe o projeto (clone o repositório ou use *Code > Download ZIP* no GitHub e extraia) e deixe o MySQL ligado. No Windows ele costuma iniciar sozinho, como serviço `MySQL80`.

As bibliotecas do projeto (`mysql-connector-j`) são baixadas automaticamente pelo Maven na primeira execução. O banco e as tabelas são criados pelo próprio programa.

### Execução

**Antes de começar:** Java 21, Maven e MySQL instalados, com o MySQL ligado e o usuário `root` sem senha.

**Opção 1: Terminal**

1. Abra o terminal na pasta do projeto (a que contém o `pom.xml`):
   - **Windows:** no Explorador de Arquivos, entre na pasta, clique na barra de endereço, digite `cmd` e aperte Enter.
   - **Mac:** abra o Terminal, digite `cd ` (com um espaço) e arraste a pasta do projeto para a janela. Aperte Enter.
2. Execute:
   ```
   mvn compile exec:java
   ```

**Opção 2: IntelliJ**

1. *File > Open* e escolha a pasta do projeto (a que contém o `pom.xml`).
2. Aguarde o Maven carregar e execute a classe `Main` (`src/main/java/br/edu/poo/m0041/Main.java`).

Ao iniciar, aparece o banner **FIRELINK - ESCOLA DE IDIOMAS**, a mensagem `Banco de dados pronto.` e o menu principal.

### Configuração (opcional)

O programa lê o arquivo `.env`; se ele não existir, usa o `.env.example`, que já funciona em uma instalação padrão do MySQL:

```
DB_HOST=localhost
DB_PORT=3306
DB_NAME=escola_idiomas
DB_USER=root
```

Para alterar algum valor, copie o `.env.example` para `.env` (`copy .env.example .env` no Windows, `cp .env.example .env` no macOS/Linux) e edite.

### Deu erro?

- **`mvn` não reconhecido:** o Maven não está instalado ou não está no PATH. Instale e abra um terminal novo.
- **Versão do Java diferente de 21:** confira com `java -version` e instale o JDK 21.
- **`Access denied for user`:** o `root` do MySQL tem senha. O projeto conecta sem senha.
- **`Communications link failure`:** o MySQL está desligado ou usa outra porta.
- **`Arquivo .env não encontrado`:** o terminal não está na pasta do projeto (a que contém o `pom.xml`).
- **Acentos estranhos no Windows:** rode `chcp 65001` antes do `mvn`.
- **Aviso da ViaCEP:** não é erro do programa. Sem internet ou com a API lenta, ele tenta 3 vezes e depois pede o endereço digitado.

## Roteiro rápido de teste

1. `1 - Professores` → `1 - Cadastrar`. CPF válido para teste: `529.982.247-25`. CEP de teste: `01001-000`.
2. `2 - Turmas` → `1 - Cadastrar` (escolha o ID do professor criado; teste uma turma presencial e uma online).
3. Liste, atualize (Enter mantém o valor atual) e exclua. Tente excluir um professor que tem turmas: o programa bloqueia.
4. `3 - Exportar backup` e depois `4 - Ler backup`.

## Estrutura

```
src/main/java/br/edu/poo/m0041
├── Main.java                 menu principal
├── config/                   Env (.env), ConexaoBanco (Singleton), DatabaseInitializer
├── model/                    Pessoa (abstrata) → Professor; Turma (abstrata) → TurmaPresencial, TurmaOnline;
│                             Endereco; interface Exportavel
├── dao/                      CrudDAO (interface), ProfessorDAO, TurmaDAO (JDBC)
├── service/                  ViaCepService, BuscaCepTask (Thread), BackupService (serialização)
├── menu/                     ProfessorMenu, TurmaMenu
├── util/                     Entrada (Scanner), Validador, Formatador, Idiomas
└── exception/                ValidacaoException, CepInvalidoException,
                              RegistroNaoEncontradoException, DaoException
```

## Onde cada assunto da disciplina aparece

| Assunto | Onde |
|---|---|
| Variáveis, `final`, `String`, laços, condicionais | em todo o código (`do/while`, `switch`, `if`) |
| Classes, objetos, construtores, atributos privados | pacote `model` |
| Herança | `Professor extends Pessoa`; `TurmaPresencial/TurmaOnline extends Turma` |
| Classe abstrata | `Pessoa`, `Turma` |
| Interface | `Exportavel`, `CrudDAO` |
| Polimorfismo | `Turma.calcularMensalidade()` e `paraTexto()` em listagens e backup |
| Arrays | `util/Idiomas` (`String[]`) |
| Tratamento de exceções | pacote `exception` + `try/catch` nos menus e DAOs |
| Entrada de dados | `util/Entrada` (Scanner) |
| Serialização | `service/BackupService` |
| Threads | `service/BuscaCepTask` usada em `ProfessorMenu.obterEndereco` |
| Padrões de projeto | DAO (`dao`), Singleton (`ConexaoBanco`) |
