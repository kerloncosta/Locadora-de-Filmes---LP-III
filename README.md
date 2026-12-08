# Sistema de Locadora de Filmes

Aplicação desktop desenvolvida em Java com JavaFX e JPA/Hibernate para o gerenciamento completo de clientes, catálogo de filmes, estoque, locações múltiplas e devoluções com recálculo proporcional de diárias e multas.

---

## 1. Descrição do Problema

O controle manual ou em planilhas de uma locadora de filmes dificulta o acompanhamento em tempo real das cópias disponíveis em estoque, aumenta o risco de erros no cálculo de diárias e multas por atraso e compromete a integridade do histórico quando clientes ou filmes vinculados a locações são alterados ou excluídos indevidamente.

---

## 2. Objetivo da Aplicação

Fornecer um sistema desktop organizado, intuitivo e confiável que centralize o cadastro de clientes e filmes, automatize o controle de disponibilidade do acervo, permita registrar múltiplos filmes em uma mesma operação de locação e assegure a consistência relacional dos dados persistidos em banco de dados local.

---

## 3. Integrantes

- **Kerlon Henrique da Costa**

---

## 4. Principais Funcionalidades

- **Gerenciamento de Clientes:**
  - Cadastro, consulta, edição e exclusão de clientes.
  - Máscaras automáticas de formatação para CPF e telefone.
  - Validação matemática de CPF (cálculo dos dígitos verificadores pelo algoritmo de módulo 11) e bloqueio de CPFs duplicados.
  - Pesquisa em tempo real por nome ou CPF utilizando Stream API.
- **Catálogo de Filmes:**
  - Cadastro, consulta, edição e exclusão de títulos com controle de quantidade disponível em estoque.
  - Validação de entradas numéricas (ano, valor da diária e quantidade) e filtro dinâmico por título, gênero ou diretor.
- **Locações com Múltiplos Filmes:**
  - Seleção de cliente e adição/remoção de múltiplos filmes disponíveis em uma lista (`ListView`) antes da confirmação.
  - Cálculo automático do valor previsto total conforme a quantidade de diárias e os filmes selecionados.
  - Persistência em lote dentro de uma única transação JPA com baixa automática no estoque.
- **Devoluções e Cálculo de Multas:**
  - Listagem de locações com filtro por status (`Todos`, `Aberta`, `Finalizada`).
  - Recálculo proporcional do valor pelas diárias efetivas em caso de devolução antecipada (respeitando a cobrança mínima de 1 diária).
  - Cálculo automático de multa por atraso (acréscimo de 50% sobre o valor da diária por dia excedente) com resumo detalhado de descontos ou acréscimos antes da confirmação.
  - Reposição automática da cópia no estoque ao finalizar a devolução.
- **Integridade Referencial, Sincronização e Interface:**
  - Bloqueio de exclusão de clientes ou filmes que possuam locações registradas no histórico.
  - Sincronização automática das tabelas e seletores ao alternar entre as abas da aplicação.
  - Ordenação padrão crescente por `ID` em todas as listagens (`Clientes`, `Filmes` e `Locações`).
  - Ícone personalizado na janela principal e diálogos estilizados por categoria (sucesso, aviso, erro e confirmação).

---

## 5. Tecnologias Utilizadas

| Categoria | Tecnologia | Versão |
| :--- | :--- | :--- |
| **Linguagem** | Java (JDK) | 17+ |
| **Interface Gráfica** | JavaFX, FXML e CSS | 21 |
| **Persistência / ORM** | Hibernate ORM (Jakarta Persistence) | 6.x |
| **Banco de Dados** | SQLite (`sqlite-jdbc`) | 3.x |
| **Build e Dependências** | Apache Maven | 3.x |
| **Controle de Versão** | Git e GitHub | — |

---

## 6. Estrutura Geral do Projeto

```text
Locadora-de-Filmes---LP-III/
├── docs/
│   ├── diagrama-classes.png
│   └── imagens/
│       ├── tela-clientes.png
│       ├── tela-filmes.png
│       └── tela-locacoes.png
├── src/
│   └── main/
│       ├── java/
│       │   └── ifrs/
│       │       └── ibiruba/
│       │           ├── controller/
│       │           │   ├── ClienteController.java
│       │           │   ├── FilmeController.java
│       │           │   ├── LocacaoController.java
│       │           │   └── MainController.java
│       │           ├── model/
│       │           │   ├── Cliente.java
│       │           │   ├── Filme.java
│       │           │   └── Locacao.java
│       │           ├── persistencia/
│       │           │   └── JPAUtil.java
│       │           ├── repository/
│       │           │   ├── ClienteRepository.java
│       │           │   ├── FilmeRepository.java
│       │           │   └── LocacaoRepository.java
│       │           ├── service/
│       │           │   ├── ClienteService.java
│       │           │   ├── FilmeService.java
│       │           │   └── LocacaoService.java
│       │           ├── util/
│       │           │   └── AlertaUtil.java
│       │           └── Main.java
│       └── resources/
│           ├── META-INF/
│           │   └── persistence.xml
│           └── view/
│               ├── ClientesView.fxml
│               ├── FilmesView.fxml
│               ├── LocacoesView.fxml
│               ├── MainView.fxml
│               ├── icone.png
│               └── style.css
├── .gitignore
├── pom.xml
└── README.md
```

---

## 7. Instruções para Configurar e Executar

### Pré-requisitos
- **JDK 17** ou superior instalado e configurado na variável de ambiente `JAVA_HOME`.
- **Apache Maven 3.x** instalado e adicionado ao `PATH` do sistema *(obrigatório apenas para execução via terminal/CMD; IDEs como NetBeans e IntelliJ já possuem Maven integrado)*.
- **Conexão com a internet** na primeira execução para o download automático das dependências do `pom.xml` (JavaFX, Hibernate e driver SQLite).

> **Nota:** Não é necessário baixar o JavaFX SDK manualmente, configurar argumentos de VM (`--module-path`) ou executar scripts SQL previamente — todas as bibliotecas e a criação automática do banco `locadora.db` são gerenciadas pelo Maven e pelo Hibernate.

### Verificar ambiente no Terminal / CMD (Opcional)
Antes de iniciar, você pode confirmar se o Java e o Maven estão acessíveis no terminal:
```bash
java -version
mvn -v
```

### 1. Clonar o repositório
```bash
git clone https://github.com/kerloncosta/Locadora-de-Filmes---LP-III.git
```

### 2. Executar via Terminal (Maven)
Entre na pasta clonada e execute o projeto:
```bash
cd Locadora-de-Filmes---LP-III
mvn clean javafx:run
```

### 3. Executar no Apache NetBeans
1. Abra o **Apache NetBeans** e acesse **File > Open Project...** (`Ctrl + Shift + O`).
2. Selecione a pasta raiz do projeto (reconhecida automaticamente como projeto Maven) e clique em **Open Project**.
3. Clique com o botão direito sobre o projeto na aba **Projects** e selecione **Build with Dependencies** para baixar as bibliotecas do `pom.xml`.
4. Para iniciar a aplicação:
   - Clique com o botão direito sobre o projeto > **Run** (`F6`), **ou**
   - Clique com o botão direito sobre o projeto > **Run Maven > Goals...**, informe `clean javafx:run` no campo *Goals* e clique em **OK**.

### 4. Executar no IntelliJ IDEA
1. Abra o **IntelliJ IDEA**, clique em **Open** e selecione o arquivo `pom.xml` (abrindo como projeto Maven).
2. Aguarde o download automático das dependências.
3. Execute a classe `ifrs.ibiruba.Main` (`Shift + F10`) ou utilize a meta `javafx:run` na aba lateral **Maven**.

### Solução de Problemas Comuns
- **`'mvn' não é reconhecido como um comando interno ou externo`:** O Apache Maven não está no `PATH` do Windows. Instale o Maven e adicione a pasta `bin` ao `PATH`, ou execute o projeto diretamente pelo **NetBeans** ou **IntelliJ IDEA**.
- **Erro de versão do Java (`UnsupportedClassVersionError`):** Verifique se a variável `JAVA_HOME` aponta para um **JDK 17** ou superior.

---

## 8. Informações sobre o Banco de Dados

- **SGBD:** SQLite (`locadora.db`), gerado automaticamente na raiz do projeto na primeira execução através da propriedade `hibernate.hbm2ddl.auto=update` configurada no `persistence.xml`.
- **Entidades e Relacionamentos:**
  - `Cliente` (`1`) $\leftrightarrow$ (`0..*`) `Locacao` (`@OneToMany` / `@ManyToOne`)
  - `Filme` (`1`) $\leftrightarrow$ (`0..*`) `Locacao` (`@OneToMany` / `@ManyToOne`)
- **Integridade e Transações:** As chaves estrangeiras estão habilitadas no SQLite e todas as operações de escrita (cadastro, edição, exclusão, locação em lote e devolução) são executadas dentro de transações explícitas com `rollback()` automático em caso de exceção. O arquivo `.db` é ignorado no `.gitignore` para evitar conflitos de binários no repositório.

---

## 9. Diagrama de Classes

![Diagrama de Classes](docs/diagrama-classes.png)

---

## 10. Prints das Principais Telas

> **Nota:** Todos os dados pessoais exibidos nas capturas de tela abaixo (nomes, CPFs, números de telefone e e-mails) são inteiramente fictícios, gerados exclusivamente para fins de teste e demonstração das funcionalidades do sistema.

### Cadastro e Consulta de Clientes
![Tela de Clientes](docs/imagens/tela-clientes.png)

### Catálogo de Filmes e Controle de Estoque
![Tela de Filmes](docs/imagens/tela-filmes.png)

### Locações Múltiplas e Devoluções
![Tela de Locações](docs/imagens/tela-locacoes.png)

---

## 11. Vídeo de Apresentação

> **Link do vídeo:** *https://youtu.be/EVeN6evAqGY*