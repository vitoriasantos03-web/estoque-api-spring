# Estoque API Spring

API REST de controle de estoque desenvolvida com Java e Spring Boot. O projeto permite cadastrar, listar, buscar, atualizar e excluir produtos, com validação dos dados de entrada, persistência via JPA e respostas de erro em JSON.

Este é um projeto de portfólio/estudo, criado para demonstrar uma API back-end organizada em camadas. Ele não está em produção e não foi feito para um cliente real.

## Tecnologias

- Java 17+
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 Database em memória (padrão, para rodar e testar sem instalar banco)
- PostgreSQL (profile `postgres`, via Docker Compose)
- Maven
- JUnit 5, Mockito e MockMvc

## Funcionalidades

- CRUD completo de produtos
- Validação de nome obrigatório, preço maior que zero e quantidade em estoque não negativa
- DTOs separados para requisição e resposta
- Tratamento consistente de erros:
  - `400` para dados inválidos, com as mensagens por campo
  - `404` para produto inexistente
- Testes automatizados de service e controller

## Estrutura do projeto

```text
src/main/java/br/com/vitoriasantos/estoque/
├── EstoqueApiApplication.java
├── controller/   # endpoints HTTP
├── service/      # regras de negócio
├── repository/   # acesso ao banco com Spring Data JPA
├── model/        # entidade Produto
├── dto/          # objetos de entrada e saída da API
└── exception/    # exceções e tratamento global de erros
```

## Como rodar

Pré-requisitos:

- JDK 17 ou superior
- Maven 3.9+ (ou uma IDE com suporte a Maven)
- Docker com Docker Compose (somente para a opção com PostgreSQL)

### Opção 1: H2 em memória (padrão)

Na raiz do projeto:

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

O banco usado por padrão é o H2 em memória, então não é preciso instalar nem configurar um banco para testar. Como ele fica só na memória, os produtos cadastrados são apagados quando a aplicação é encerrada. Os testes automatizados (`mvn test`) também usam H2.

### Opção 2: PostgreSQL via Docker Compose

O `docker-compose.yml` sobe apenas o PostgreSQL (a aplicação continua rodando com Maven, fora do Docker, para o ciclo de desenvolvimento ficar simples). Os dados persistem em um volume do Docker entre reinicializações.

1. Suba o banco:

```bash
docker compose up -d
docker compose ps   # aguarde o status "healthy"
```

2. Rode a API com o profile `postgres`:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

A API sobe em `http://localhost:8080`, agora salvando os produtos no PostgreSQL. Para parar o banco depois: `docker compose down` (adicione `-v` se quiser apagar também os dados).

#### Variáveis de ambiente

A conexão com o PostgreSQL é configurada por variáveis de ambiente, lidas em `src/main/resources/application-postgres.properties`. Os padrões abaixo são apenas para desenvolvimento local e já combinam com o `docker-compose.yml`, então nenhum ajuste é necessário para testar na sua máquina:

| Variável | Padrão (desenvolvimento) | Descrição |
|---|---|---|
| `DB_HOST` | `localhost` | Host do PostgreSQL |
| `DB_PORT` | `5432` | Porta do PostgreSQL |
| `DB_NAME` | `estoque` | Nome do banco |
| `DB_USERNAME` | `estoque` | Usuário do banco |
| `DB_PASSWORD` | `estoque_dev` | Senha do banco (só desenvolvimento) |
| `JPA_DDL_AUTO` | `update` | Estratégia do Hibernate para as tabelas |

Para usar valores diferentes, copie `.env.example` para `.env` e ajuste: o Docker Compose lê o `.env` automaticamente. A aplicação Spring Boot não lê o `.env` sozinha, então exporte as mesmas variáveis no terminal antes de rodar a API (por exemplo, `export DB_PASSWORD=minha_senha_local`). O arquivo `.env` está no `.gitignore`: nunca versione senhas reais nem use os padrões acima fora da sua máquina.

## Endpoints

| Método | Rota | Descrição | Status de sucesso |
|---|---|---|---|
| `POST` | `/api/produtos` | Cria um produto | `201 Created` |
| `GET` | `/api/produtos` | Lista todos os produtos | `200 OK` |
| `GET` | `/api/produtos/{id}` | Busca um produto pelo id | `200 OK` |
| `PUT` | `/api/produtos/{id}` | Atualiza um produto | `200 OK` |
| `DELETE` | `/api/produtos/{id}` | Exclui um produto | `204 No Content` |

### Criar produto

```bash
curl -X POST http://localhost:8080/api/produtos \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Teclado mecânico",
    "descricao": "Teclado ABNT2 com switches silenciosos",
    "preco": 249.90,
    "quantidadeEstoque": 12
  }'
```

Resposta:

```json
{
  "id": 1,
  "nome": "Teclado mecânico",
  "descricao": "Teclado ABNT2 com switches silenciosos",
  "preco": 249.90,
  "quantidadeEstoque": 12
}
```

### Listar produtos

```bash
curl http://localhost:8080/api/produtos
```

### Buscar produto por id

```bash
curl http://localhost:8080/api/produtos/1
```

### Atualizar produto

```bash
curl -X PUT http://localhost:8080/api/produtos/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nome": "Teclado mecânico",
    "descricao": "Teclado ABNT2 com switches silenciosos",
    "preco": 229.90,
    "quantidadeEstoque": 10
  }'
```

### Excluir produto

```bash
curl -X DELETE http://localhost:8080/api/produtos/1
```

### Exemplo de erro de validação

Enviar um produto sem nome, com preço zero ou quantidade negativa retorna `400 Bad Request`:

```json
{
  "timestamp": "2026-12-14T16:30:00",
  "status": 400,
  "erro": "Dados inválidos",
  "mensagem": "Verifique os campos informados",
  "campos": {
    "nome": "O nome é obrigatório",
    "preco": "O preço deve ser maior que zero",
    "quantidadeEstoque": "A quantidade em estoque não pode ser negativa"
  }
}
```

Buscar, atualizar ou excluir um id inexistente retorna `404 Not Found` no mesmo formato de erro.

## Como testar

```bash
mvn test
```

Os testes cobrem:

- criação e atualização de produto no service
- exceção ao buscar produto inexistente
- criação via HTTP retornando `201` e o cabeçalho `Location`
- validação retornando `400` com mensagens por campo
- produto inexistente retornando `404`

## Decisões do projeto

- **Camadas simples e separadas:** o controller cuida só de HTTP, o service concentra as regras e o repository cuida da persistência. Isso deixa o código fácil de explicar e de testar.
- **DTOs com `record`:** a entidade JPA não é exposta diretamente na API. Entrada e saída têm formatos próprios e explícitos.
- **Preço com `BigDecimal`:** valores monetários não devem usar `double`, que pode gerar erros de arredondamento.
- **H2 em memória por padrão, PostgreSQL por profile:** qualquer pessoa consegue rodar e testar o projeto sem instalar banco; com o profile `postgres` e o Docker Compose, a mesma API usa PostgreSQL real, com credenciais vindas de variáveis de ambiente. Como a entidade usa apenas JPA padrão (sem SQL específico de banco), nenhum código muda entre os dois bancos.
- **Sem autenticação nesta versão:** o foco é o CRUD e a organização da API. Segurança seria um próximo passo, não algo escondido ou simulado.

## Próximos passos

- Paginação e busca por nome na listagem
- Controle de entrada e saída de estoque, com histórico de movimentações
- Autenticação e autorização com Spring Security
- Documentação interativa com OpenAPI/Swagger
- Testes de integração com banco real usando Testcontainers
- Migrações versionadas do banco com Flyway (substituindo o `ddl-auto=update`)
- Dockerfile para a aplicação e deploy com PostgreSQL

## Autora

Vitória Santos — desenvolvedora full stack em Maceió/AL.

- GitHub: https://github.com/vitoriasantos03-web
- LinkedIn: https://www.linkedin.com/in/vitoria-santos-217332270/
