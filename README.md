# Estoque API Spring

API REST de controle de estoque desenvolvida com Java e Spring Boot. O projeto permite cadastrar, listar, buscar, atualizar e excluir produtos, com validação dos dados de entrada, persistência via JPA e respostas de erro em JSON.

Este é um projeto de portfólio/estudo, criado para demonstrar uma API back-end organizada em camadas. Ele não está em produção e não foi feito para um cliente real.

## Tecnologias

- Java 17+
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Bean Validation
- H2 Database em memória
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

Na raiz do projeto:

```bash
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`.

O banco usado por padrão é o H2 em memória, então não é preciso instalar nem configurar um banco para testar. Como ele fica só na memória, os produtos cadastrados são apagados quando a aplicação é encerrada.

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
- **H2 em memória por padrão:** qualquer pessoa consegue rodar o projeto sem instalar banco. A troca para PostgreSQL está descrita abaixo.
- **Sem autenticação nesta versão:** o foco é o CRUD e a organização da API. Segurança seria um próximo passo, não algo escondido ou simulado.

## Como trocar para PostgreSQL

1. Adicione a dependência do driver no `pom.xml`:

```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

2. Ajuste `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/estoque
spring.datasource.username=seu_usuario
spring.datasource.password=sua_senha
spring.datasource.driver-class-name=org.postgresql.Driver
spring.jpa.hibernate.ddl-auto=update
```

Em um ambiente real, usuário e senha devem vir de variáveis de ambiente, nunca ficar versionados no repositório.

## Próximos passos

- Paginação e busca por nome na listagem
- Controle de entrada e saída de estoque, com histórico de movimentações
- Autenticação e autorização com Spring Security
- Documentação interativa com OpenAPI/Swagger
- Testes de integração com banco real usando Testcontainers
- Deploy com PostgreSQL e variáveis de ambiente

## Autora

Vitória Santos — desenvolvedora full stack em Maceió/AL.

- GitHub: https://github.com/vitoriasantos03-web
- LinkedIn: https://www.linkedin.com/in/vitoria-santos-217332270/
