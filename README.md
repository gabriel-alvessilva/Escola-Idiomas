# Escola de Idiomas

**Autor:** Gabriel Alves da Silva

Projeto desenvolvido para a disciplina de Programação Orientada a Objetos (POO).

Aplicação de console em Java com CRUD completo de **Professor (1) : Turma (N)**, persistência em **MySQL** via JDBC e integração com a API pública **ViaCEP**.

## Funcionalidades

- **CRUD** de professores e turmas (cadastrar, listar, buscar, atualizar e excluir), com validação de formato de CPF (11 dígitos), e-mail, telefone, CEP e demais campos.
- **ViaCEP:** o CEP preenche o endereço do professor. Se a rede falhar, tenta 3 vezes e depois pede o endereço manualmente.
- **Backup** por serialização em `backup/escola.ser`.
- O banco e as tabelas são **criados automaticamente** na primeira execução.

## Dependências necessárias

| Item | Versão | Download |
|---|---|---|
| JDK | 21 | [Adoptium](https://adoptium.net/) |
| Maven | 3.9 ou superior | [maven.apache.org](https://maven.apache.org/download.cgi) |
| MySQL Server | 8.x | [dev.mysql.com](https://dev.mysql.com/downloads/mysql/) |
| mysql-connector-j | 9.1.0 | baixado automaticamente pelo Maven (já está no `pom.xml`) |

É preciso ter internet (Maven e ViaCEP).

**O projeto não usa senha:** ele conecta ao MySQL apenas com o usuário `root`. Para isso, o `root` do MySQL precisa estar configurado sem senha.

## Instalação

**Windows:** instale o JDK, o Maven (adicione a pasta `bin` dele ao `Path`) e o MySQL pelos links acima. O MySQL inicia sozinho como serviço.

**macOS (Homebrew):**
```
brew install --cask temurin@21
brew install maven mysql
brew services start mysql
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
```

**Linux (Ubuntu 22.04 ou superior):**
```
sudo apt update
sudo apt install openjdk-21-jdk maven mysql-server
sudo systemctl start mysql
sudo mysql -e "ALTER USER 'root'@'localhost' IDENTIFIED WITH caching_sha2_password BY '';"
```

Confira com `java -version` (deve mostrar 21) e `mvn -v`.

## Como executar

1. Baixe o projeto:
   ```
   git clone https://github.com/gabriel-alvessilva/Escola-Idiomas.git
   cd Escola-Idiomas
   ```
   Ou use *Code > Download ZIP* no GitHub e extraia.
2. Deixe o MySQL ligado.
3. Abra o terminal na pasta do projeto (a que contém o `pom.xml`):
   - **Windows:** no Explorador de Arquivos, entre na pasta, clique na barra de endereço, digite `cmd` e aperte Enter.
   - **macOS:** abra o Terminal, digite `cd ` (com um espaço) e arraste a pasta do projeto para a janela. Aperte Enter.
   - **Linux:** abra o terminal e use `cd` até a pasta do projeto.
4. Execute:
   ```
   mvn compile exec:java
   ```

Na primeira vez o Maven baixa as dependências. Aparece o banner **ESCOLA DE IDIOMAS** e o menu principal.

**Alternativa (IntelliJ):** *File > Open*, escolha a pasta do projeto, aguarde o Maven carregar e execute a classe `Main`.

**Teste rápido:** cadastre um professor (CPF com 11 dígitos, por exemplo `111.111.111-11`; CEP: `01001-000`) e depois uma turma presencial e uma online.

## Deu erro?

- **`mvn` não reconhecido, ou Java diferente de 21:** instale o Maven e o JDK 21 e abra um terminal novo.
- **`Access denied for user`:** o `root` do MySQL tem senha. Para remover, rode no MySQL `ALTER USER 'root'@'localhost' IDENTIFIED BY '';` (no Linux, use o comando da instalação).
- **`Communications link failure`:** o MySQL está desligado ou usa outra porta.
- **`Arquivo .env não encontrado`:** o terminal não está na pasta do projeto (a que contém o `pom.xml`).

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
├── util/                     Entrada (Scanner), Validador, Formatador, Idiomas, Escola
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
