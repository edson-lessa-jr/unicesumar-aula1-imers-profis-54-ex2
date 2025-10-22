# Mini–Estudo de Caso: API REST de Lista de Tarefas

**Autor:** prof Edson Orivaldo Lessa Junior
**Disciplina:** Imersão Profissional
**Ciclo:** 54
**Universidade:** Unicesumar

-----

## 1\. Visão Geral do Projeto

Este projeto é uma API REST (Application Programming Interface RESTful) completa, porém minimalista, para gerenciar uma "Lista de Tarefas". Ele foi desenvolvido usando **Spring Boot** e demonstra conceitos fundamentais de desenvolvimento backend moderno.

O objetivo é permitir que um aplicativo cliente (como um site, um app mobile ou ferramentas como o Postman) possa:

* Listar todas as tarefas (com paginação).
* Buscar uma tarefa específica pelo seu ID.
* Criar uma nova tarefa.
* Atualizar uma tarefa existente (de forma total ou parcial).
* Remover uma tarefa.

**Stack de Tecnologia Principal:**

* **Java 17**
* **Spring Boot 3.3.3**: Framework principal que simplifica a criação de aplicações Java.
* **Spring Web**: Para criar os endpoints REST (a API).
* **Spring Data JPA**: Para facilitar a comunicação com o banco de dados.
* **H2 Database**: Um banco de dados em memória, ótimo para desenvolvimento e testes.
* **Maven**: Para gerenciamento das dependências (bibliotecas) do projeto.

## 2\. Como Executar o Projeto

Você precisará ter o Java 17 (ou superior) e o Maven instalados.

1.  **Compilar o projeto:**

    ```bash
    # Limpa o projeto, compila o código e empacota (sem rodar os testes)
    mvn -q -DskipTests clean package
    ```

2.  **Executar a aplicação:**

    ```bash
    # Inicia o servidor Spring Boot (que estará acessível em http://localhost:8080)
    mvn spring-boot:run
    ```

### Acessando o Banco de Dados (H2 Console)

Como estamos usando um banco de dados H2 em memória, o Spring Boot pode nos fornecer uma interface web para visualizarmos as tabelas e dados diretamente.

* **URL:** [http://localhost:8080/h2-console](https://www.google.com/search?q=http://localhost:8080/h2-console)
* **JDBC URL:** `jdbc:h2:mem:tarefasdb` (Copie e cole este valor no campo "JDBC URL")
* **Usuário:** `sa`
* **Senha:** (deixe em branco)

Ao conectar, você verá a tabela `TAREFAS` e poderá executar consultas SQL, como `SELECT * FROM TAREFAS`. O projeto já insere 3 tarefas iniciais através do arquivo `import.sql`.

## 3\. Conceitos-Chave Aplicados

Este projeto é estruturado seguindo o padrão de **Arquitetura em Camadas**, que separa as responsabilidades da aplicação.

### O Fluxo de uma Requisição (MVC no REST)

Quando você faz uma requisição (ex: `GET /tarefas`), este é o caminho que a informação percorre:

**Cliente (View) → Controller → Service → Repository → Model (Entity) → Banco de Dados**

1.  **`TarefaController.java` (Camada de Controle)**

    * **Responsabilidade:** É a porta de entrada da API. Recebe as requisições HTTP (GET, POST, etc.).
    * **O que faz:** Desempacota os dados da requisição (JSON, parâmetros de URL), chama o `TarefaService` para executar a lógica de negócio e, por fim, converte a resposta do serviço em um JSON para o cliente.
    * Não contém regras de negócio, apenas orquestra o fluxo.

2.  **`TarefaService.java` (Camada de Serviço)**

    * **Responsabilidade:** É o "cérebro" da aplicação. Contém as regras de negócio.
    * **O que faz:** Decide *como* uma tarefa deve ser criada, atualizada ou buscada. Ele usa o `TarefaRepository` para buscar ou salvar dados no banco. É aqui que validações complexas (que não são apenas sobre o formato do dado) deveriam morar.

3.  **`TarefaRepository.java` (Camada de Repositório)**

    * **Responsabilidade:** É a camada de acesso a dados (Data Access Layer - DAL).
    * **O que faz:** É uma interface que estende `JpaRepository`. Ao fazer isso, o Spring Data JPA **automaticamente** nos dá todos os métodos comuns de banco de dados (`findById`, `findAll`, `save`, `deleteById`, etc.), sem precisarmos escrever uma linha de SQL.

4.  **`Tarefa.java` (Camada de Modelo/Entidade)**

    * **Responsabilidade:** Representa a estrutura dos dados no banco de dados.
    * **O que faz:** É uma classe Java "pura" (POJO) anotada com `@Entity`. O JPA usa essa classe para criar automaticamente a tabela `tarefas` no banco H2. Cada atributo da classe (como `id`, `titulo`, `status`) vira uma coluna na tabela.

### DTOs (Data Transfer Objects)

Você notará que o `Controller` não recebe ou devolve diretamente a entidade `Tarefa`. Em vez disso, ele usa classes DTO:

* **`TarefaRequest.java`** / **`TarefaPatchRequest.java`**

    * **Propósito:** Definem a "forma" dos dados que o cliente *envia* para a API (o JSON do *body*).
    * **Por que usar?** Permite que o cliente envie apenas os dados necessários (ex: sem o `id` ao criar) e nos permite usar **Validações** (como `@NotBlank`, `@Size`) para garantir que os dados recebidos são válidos antes de chegarem à camada de serviço.

* **`TarefaResponse.java`**

    * **Propósito:** Define a "forma" dos dados que a API *devolve* para o cliente.
    * **Por que usar?** Permite "esconder" campos internos do modelo (como senhas, se existissem) e formatar a resposta da maneira que o cliente espera.

### Tratamento de Exceções (`ApiExceptionHandler.java`)

Esta classe, anotada com `@RestControllerAdvice`, intercepta exceções que ocorrem na aplicação (como uma `EntityNotFoundException` quando uma tarefa não é encontrada) e as transforma em respostas JSON amigáveis para o cliente, em vez de um "stack trace" de erro feio.

## 4\. Endpoints da API (Como usar)

Use um cliente HTTP como o Postman ou Insomnia para testar. (Uma coleção do Postman está incluída no projeto: `postman-collection.json`).

-----

#### `GET /tarefas`

* **Ação:** Lista todas as tarefas de forma paginada.
* **Parâmetros de URL (Opcionais):**
    * `page`: número da página (começa em 0).
    * `size`: quantidade de itens por página.
    * `sort`: campo para ordenação (ex: `titulo,asc`).
* **Exemplo:** `http://localhost:8080/tarefas?page=0&size=5&sort=titulo,asc`
* **Resposta (Body):** Um objeto de paginação com a lista de tarefas.

-----

#### `GET /tarefas/{id}`

* **Ação:** Busca uma tarefa específica pelo seu ID.
* **Exemplo:** `http://localhost:8080/tarefas/1`
* **Resposta (Body):** O JSON da tarefa encontrada.
  ```json
  { "id": 1, "titulo": "Estudar MVC", "status": "ABERTA" }
  ```

-----

#### `POST /tarefas`

* **Ação:** Cria uma nova tarefa.
* **URL:** `http://localhost:8080/tarefas`
* **Body (JSON):**
  ```json
  { "titulo": "Estudar REST", "status": "ABERTA" }
  ```
* **Resposta (Body):** A tarefa criada, agora com o `id`.

-----

#### `PUT /tarefas/{id}`

* **Ação:** Atualiza **totalmente** uma tarefa. (Método `atualizar` no serviço).
* **Exige que todos os campos sejam enviados** (neste projeto, `titulo` e `status` são obrigatórios no PUT).
* **Exemplo:** `http://localhost:8080/tarefas/1`
* **Body (JSON):**
  ```json
  { "titulo": "Revisar MVC", "status": "CONCLUIDA" }
  ```
* **Resposta (Body):** A tarefa atualizada.

-----

#### `PATCH /tarefas/{id}`

* **Ação:** Atualiza **parcialmente** uma tarefa. (Método `patch` no serviço).
* **Permite enviar apenas os campos que você quer mudar.**
* **Exemplo:** `http://localhost:8080/tarefas/1`
* **Body (JSON):**
  ```json
  { "status": "CONCLUIDA" }
  ```
* **Resposta (Body):** A tarefa atualizada.

-----

#### `DELETE /tarefas/{id}`

* **Ação:** Remove uma tarefa.
* **Exemplo:** `http://localhost:8080/tarefas/1`
* **Resposta:** Sem conteúdo (Status HTTP 204 No Content).

## 5\. Análise dos Arquivos Principais

* `pom.xml`: O "RG" do projeto Maven. Define o nome, a versão do Java (17) e todas as dependências (Spring Boot, Web, JPA, H2).
* `application.yml`: Arquivo de configuração principal do Spring Boot. Define a porta do servidor (8080), as configurações do banco de dados H2 (incluindo o caminho `/h2-console`) e manda o JPA mostrar os comandos SQL que está executando (`show-sql: true`).
* `TarefasApplication.java`: O ponto de entrada que "liga" o Spring Boot.
* `import.sql`: Um script SQL que o Spring Boot executa na inicialização para popular o banco com dados iniciais (útil para testes).