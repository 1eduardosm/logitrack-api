# LogiTrack API — Java

API REST de logística e transporte, migrada de TypeScript/Fastify para Java 21 e Spring Boot. O banco continua sendo PostgreSQL, com as tabelas e relacionamentos originais.

## Tecnologias e arquitetura

Java 21, Spring Boot, Spring Data JPA, Jakarta Validation, PostgreSQL, Maven, Docker Compose e Springdoc OpenAPI. Fluxo: Controller → Service → Repository → PostgreSQL. Para preservar as pastas do repositório original, o `pom.xml` define `src` como diretório dos fontes Java. A configuração fica em `src/main/resources`; os testes, em `src/test/java`.

## Como executar

Configure `.env` a partir de `.env.example` (não versione a senha). Com Docker Desktop aberto:

```sh
mvn clean package -DskipTests
docker compose up -d postgres
docker compose exec postgres psql -U postgres -d logitrack -c "ALTER TABLE entrega ADD COLUMN IF NOT EXISTS cep VARCHAR(8);"
docker compose up -d --build
```

O comando ALTER é necessário para volumes antigos que ainda não possuam a coluna CEP; use o usuário e banco configurados no seu ambiente se forem diferentes dos padrões. Não execute `docker compose down -v` se quiser manter os dados.

- API: http://localhost:3333
- Swagger: http://localhost:3333/docs
- OpenAPI: http://localhost:3333/v3/api-docs
- Health check: `GET /health/database`
- Testes automatizados: `mvn test`

## Endpoints

| Método | Motoristas | Veículos | Entregas |
|---|---|---|---|
| GET | /motoristas | /veiculos | /entregas |
| GET | /motoristas/{id} | /veiculos/{id} | /entregas/{id} |
| POST | /motoristas | /veiculos | /entregas |
| PUT | /motoristas/{id} | /veiculos/{id} | /entregas/{id} |
| DELETE | /motoristas/{id} | /veiculos/{id} | /entregas/{id} |

Consulta de endereço: `GET /cep/{cep}`.

Listagens: `page` (a partir de 1), `limit` (1–100), `sortBy`, `order` (`asc` ou `desc`).

| Entidade | Filtros | Campos de ordenação |
|---|---|---|
| Motorista | nome | id, nome |
| Veículo | placa, modelo | id, placa, modelo, capacidade_kg, ano |
| Entrega | status, motorista_id, veiculo_id | id, status, data_entrega |

## Modelagem

```mermaid
erDiagram
    MOTORISTA ||--o{ ENTREGA : realiza
    VEICULO ||--o{ ENTREGA : transporta
    MOTORISTA {
        int id PK
        string nome
        string cpf UK
        string cnh UK
        string telefone
    }
    VEICULO {
        int id PK
        string placa UK
        string modelo
        decimal capacidade_kg
        int ano
    }
    ENTREGA {
        int id PK
        string descricao
        string endereco_destino
        string cep
        date data_entrega
        string status
        int motorista_id FK
        int veiculo_id FK
    }
```

## Carta-desafio — integração externa com fallback

Issue original: [#8](https://github.com/1eduardosm/logitrack-api/issues/8). Implementação original TypeScript: [PR #9](https://github.com/1eduardosm/logitrack-api/pull/9).

Como operador de uma transportadora, quero completar o endereço a partir do CEP para reduzir erros de digitação sem impedir o cadastro quando o serviço externo falhar.

O `POST /entregas` consulta o ViaCEP quando o CEP é informado. A chamada usa o HttpClient nativo do Java, limite de dois segundos e validação do HTTP/JSON e do endereço. Em caso de falha, utiliza o endereço manual. O `GET /entregas/{id}` devolve o endereço persistido; o `PUT` permite corrigir o endereço sem consultar novamente o ViaCEP. A URL externa é configurável por `VIACEP_BASE_URL`.

## Validações e respostas

CPF com 11 dígitos e dígitos verificadores válidos; placa antiga ou Mercosul, normalizada em maiúsculas; capacidade positiva; ano 1900–2100; chaves estrangeiras válidas; CEP opcional de 8 dígitos; status PENDENTE, EM_TRANSITO, ENTREGUE ou CANCELADA. O banco protege exclusões de registros vinculados.

HTTP: 200 consulta/atualização, 201 cadastro, 204 exclusão, 400 entrada inválida, 404 inexistente, 409 conflito, 422 regra de negócio, 500 erro inesperado e 503 banco indisponível na rota de saúde.

Consulte [exemplos Java](docs/exemplos-java.md). Os exemplos representam respostas esperadas, não testes executados. Registre evidências reais após rodar a aplicação.

## Integrantes

Arthur Marcelino Maciel e Eduardo Samuel Barbosa de Moraes.