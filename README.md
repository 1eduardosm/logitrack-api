# LogiTrack API

## 1. Sobre o projeto

A LogiTrack API é uma API RESTful voltada ao gerenciamento de motoristas, veículos e entregas no setor de logística e transporte.

O projeto tem como objetivo centralizar informações relacionadas ao transporte de mercadorias, facilitando o cadastro, a consulta, a atualização e a exclusão de registros.

Além disso, a API possui integração com o ViaCEP para preenchimento automático de endereços, reduzindo erros de digitação e permitindo o cadastro de entregas mesmo quando o serviço externo estiver indisponível.

## 2. Tema

Logística e Transporte.

## 3. Integrantes e responsabilidades

### Arthur Marcelino Maciel

- Implementação do CRUD de veículos.
- Desenvolvimento e migração da API para Java e Spring Boot.
- Implementação das entidades, DTOs, repositories, services e controllers em Java.
- Configuração do Swagger.
- Testes automatizados e funcionais.
- Documentação do projeto.

### Eduardo Samuel Barbosa de Moraes

- Implementação dos CRUDs de motoristas e entregas na API original.
- Configuração do Docker e PostgreSQL.
- Implementação inicial da integração com ViaCEP.
- Revisão e reorganização da arquitetura Java.
- Remoção da estrutura antiga em TypeScript.
- Melhoria no cadastro de entregas utilizando somente o CEP.
- Integração e revisão final do projeto.

## 4. Tecnologias utilizadas

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- Jakarta Validation
- PostgreSQL
- Maven
- Docker
- Docker Compose
- Swagger / OpenAPI
- JUnit
- Mockito
- Git e GitHub
- ViaCEP

## 5. Arquitetura do projeto

O projeto utiliza arquitetura em camadas para separar responsabilidades e facilitar a manutenção do código.

- **Controller:** recebe as requisições HTTP e retorna as respostas.
- **Service:** contém as regras de negócio.
- **Repository:** realiza o acesso ao banco de dados.
- **DTO:** define os dados de entrada e saída da API.
- **Entities:** representa as entidades persistidas no banco.
- **Errors:** realiza o tratamento centralizado de exceções.
- **Config:** contém as configurações da aplicação.

Fluxo da aplicação:

Cliente HTTP → Controller → Service → Repository → PostgreSQL.

### Estrutura de diretórios

    logitrack-api/
    ├── database/
    │   └── init.sql
    ├── docs/
    ├── src/
    │   ├── main/
    │   │   ├── java/
    │   │   │   ├── config/
    │   │   │   ├── controllers/
    │   │   │   ├── dtos/
    │   │   │   ├── entities/
    │   │   │   ├── errors/
    │   │   │   ├── repositories/
    │   │   │   └── services/
    │   │   └── resources/
    │   │       └── application.properties
    │   └── test/
    │       └── java/
    ├── .env.example
    ├── Dockerfile
    ├── docker-compose.yml
    ├── pom.xml
    └── README.md

## 6. Entidades

### Motorista

Responsável por realizar as entregas.

| Atributo | Descrição |
|---|---|
| id | Identificador único |
| nome | Nome do motorista |
| cpf | CPF único do motorista |
| cnh | Carteira Nacional de Habilitação |
| telefone | Telefone para contato |

### Veículo

Representa o veículo utilizado no transporte.

| Atributo | Descrição |
|---|---|
| id | Identificador único |
| placa | Placa única do veículo |
| modelo | Modelo do veículo |
| capacidade_kg | Capacidade de carga em quilogramas |
| ano | Ano de fabricação |

### Entrega

Representa uma operação de transporte.

| Atributo | Descrição |
|---|---|
| id | Identificador único |
| descricao | Descrição da entrega |
| endereco_destino | Endereço de destino |
| cep | CEP do destino |
| data_entrega | Data da entrega |
| status | Situação da entrega |
| motorista_id | Motorista responsável |
| veiculo_id | Veículo utilizado |

### Relacionamentos

- Um motorista pode realizar várias entregas (1:N).
- Um veículo pode ser utilizado em várias entregas (1:N).
- Cada entrega está vinculada a um motorista e a um veículo.

### Diagrama UML

![Diagrama UML](docs/uml.png)

O modelo atual inclui também o atributo CEP na entidade Entrega, adicionado durante a implementação da carta-desafio.

## 7. DTOs de entrada e saída

Os DTOs são utilizados para controlar os dados recebidos e retornados pela API, evitando a exposição direta das entidades do banco.

| DTO | Entrada | Saída |
|---|---|---|
| MotoristaDTO | nome, cpf, cnh, telefone | id e dados do motorista |
| VeiculoDTO | placa, modelo, capacidade_kg, ano | id e dados do veículo |
| EntregaDTO | descricao, endereco_destino, cep, data_entrega, status, motorista_id, veiculo_id | id e dados da entrega |
| PaginaDTO | Parâmetros de paginação recebidos pela rota | Lista de registros e informações de paginação |

## 8. Endpoints da API

### Motoristas

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /motoristas | Listar motoristas |
| GET | /motoristas/{id} | Consultar motorista |
| POST | /motoristas | Cadastrar motorista |
| PUT | /motoristas/{id} | Atualizar motorista |
| DELETE | /motoristas/{id} | Excluir motorista |

### Veículos

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /veiculos | Listar veículos |
| GET | /veiculos/{id} | Consultar veículo |
| POST | /veiculos | Cadastrar veículo |
| PUT | /veiculos/{id} | Atualizar veículo |
| DELETE | /veiculos/{id} | Excluir veículo |

### Entregas

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /entregas | Listar entregas |
| GET | /entregas/{id} | Consultar entrega |
| POST | /entregas | Cadastrar entrega |
| PUT | /entregas/{id} | Atualizar entrega |
| DELETE | /entregas/{id} | Excluir entrega |

### Endpoints adicionais

| Método | Endpoint | Descrição |
|---|---|---|
| GET | /cep/{cep} | Consultar endereço pelo CEP |
| GET | /health/database | Verificar conexão com PostgreSQL |
| GET | /docs | Interface Swagger |
| GET | /v3/api-docs | Especificação OpenAPI |

## 9. Validações e regras de negócio

### Motoristas

- Nome obrigatório.
- CPF com 11 dígitos e dígitos verificadores válidos.
- CPF e CNH não podem ser duplicados.
- Não é permitido excluir motoristas com entregas vinculadas.

### Veículos

- Placa no formato antigo ou Mercosul.
- Placa não pode ser duplicada.
- Modelo obrigatório.
- Capacidade de carga maior que zero.
- Ano entre 1900 e 2100.
- Não é permitido excluir veículos com entregas vinculadas.

### Entregas

- Descrição obrigatória.
- Motorista e veículo devem existir.
- CEP deve possuir oito dígitos quando informado.
- Deve possuir endereço manual ou endereço obtido pela integração com ViaCEP.
- Status deve corresponder a um dos valores permitidos.

Status disponíveis:

- PENDENTE
- EM_TRANSITO
- ENTREGUE
- CANCELADA

## 10. Tratamento de erros HTTP

A API possui tratamento centralizado de exceções, retornando códigos HTTP apropriados para cada situação.

| Código | Descrição |
|---|---|
| 200 | Consulta ou atualização realizada |
| 201 | Cadastro realizado |
| 204 | Exclusão realizada |
| 400 | Dados inválidos |
| 404 | Registro não encontrado |
| 409 | Conflito de dados ou relacionamento |
| 422 | Violação de regra de negócio |
| 500 | Erro interno inesperado |
| 503 | Banco indisponível na verificação de conexão |

Exemplo de resposta para cadastro de entrega sem endereço válido:

    {
      "message": "Informe um CEP válido ou um endereço manual",
      "status": "error"
    }

Código HTTP retornado: 400 Bad Request.

## 11. Paginação, filtros e ordenação

Os endpoints de listagem permitem consultar registros de maneira organizada.

| Parâmetro | Descrição |
|---|---|
| page | Número da página, iniciando em 1 |
| limit | Quantidade de registros por página, entre 1 e 100 |
| sortBy | Campo utilizado na ordenação |
| order | Ordem crescente (asc) ou decrescente (desc) |

### Filtros disponíveis

| Entidade | Filtros |
|---|---|
| Motorista | nome |
| Veículo | placa, modelo |
| Entrega | status, motorista_id, veiculo_id |

### Exemplos de requisições

    GET /motoristas?page=1&limit=10

    GET /veiculos?modelo=Gol

    GET /veiculos?sortBy=ano&order=desc

    GET /entregas?status=PENDENTE

### Exemplo de resposta

    {
      "data": [
        {
          "id": 1,
          "placa": "ABC1D23",
          "modelo": "Volkswagen Gol G6",
          "capacidade_kg": 500.00,
          "ano": 2013
        }
      ],
      "pagination": {
        "page": 1,
        "limit": 10,
        "total": 1,
        "totalPages": 1
      }
    }

## 12. Carta-desafio — Integração externa com fallback

### História de usuário

Como operador de uma transportadora, quero completar o endereço de entrega a partir do CEP, para reduzir erros de digitação e evitar cadastrar entregas em endereço inválido.

Uma falha no serviço externo não deve impedir o cadastro da entrega.

### Critérios de aceite

- [x] O cadastro ou consulta de entrega valida ou completa o endereço a partir do CEP utilizando uma API pública.
- [x] A chamada externa possui timeout curto e a resposta é validada antes de ser utilizada.
- [x] Em caso de falha ou indisponibilidade, o cadastro continua utilizando o endereço manual, sem retornar HTTP 500 por causa da integração, permitindo a correção posterior do endereço.

### Implementação

A integração foi realizada utilizando a API pública ViaCEP e o HttpClient nativo do Java.

O funcionamento ocorre da seguinte forma:

1. O operador informa o CEP no cadastro da entrega.
2. O backend realiza uma consulta ao ViaCEP.
3. A requisição possui timeout de dois segundos.
4. A resposta HTTP e os dados recebidos são validados.
5. Caso o endereço seja encontrado, ele é preenchido automaticamente.
6. Caso o serviço falhe, o endereço informado manualmente é utilizado.
7. O endereço e o CEP são armazenados no PostgreSQL.
8. O operador pode corrigir o endereço posteriormente pelo PUT.

Caso não exista endereço automático nem manual, a API retorna HTTP 400.

### Arquivos envolvidos

- `src/main/java/services/CepService.java`
- `src/main/java/services/EntregaService.java`
- `src/main/java/controllers/CepController.java`
- `src/main/java/controllers/EntregaController.java`
- `src/main/java/dtos/EntregaDTO.java`
- `src/main/java/entities/Entrega.java`

### Endpoints envolvidos

- POST /entregas
- GET /entregas/{id}
- PUT /entregas/{id}
- GET /cep/{cep}

### Exemplo de cadastro automático

Requisição:

    POST /entregas

    {
      "descricao": "Teste E3 CEP automatico",
      "cep": "01001000",
      "motorista_id": 1,
      "veiculo_id": 1
    }

Resposta obtida — HTTP 201:

    {
      "id": 11,
      "descricao": "Teste E3 CEP automatico",
      "endereco_destino": "Praça da Sé, Sé, São Paulo, SP",
      "cep": "01001000",
      "data_entrega": null,
      "status": "PENDENTE",
      "motorista_id": 1,
      "veiculo_id": 1
    }

### Exemplo de fallback com serviço indisponível

Requisição:

    POST /entregas

    {
      "descricao": "Teste E3 API indisponivel",
      "cep": "01001000",
      "endereco_destino": "Rua Manual, 200, Ararangua SC",
      "motorista_id": 1,
      "veiculo_id": 1
    }

Resposta obtida — HTTP 201:

    {
      "id": 13,
      "descricao": "Teste E3 API indisponivel",
      "endereco_destino": "Rua Manual, 200, Ararangua SC",
      "cep": "01001000",
      "data_entrega": null,
      "status": "PENDENTE",
      "motorista_id": 1,
      "veiculo_id": 1
    }

### Histórico da implementação

- [Issue #8 — Carta-desafio](https://github.com/1eduardosm/logitrack-api/issues/8)
- [PR #9 — Integração ViaCEP](https://github.com/1eduardosm/logitrack-api/pull/9)
- [PR #11 — Migração para Java](https://github.com/1eduardosm/logitrack-api/pull/11)
- [PR #12 — Revisão da arquitetura Java](https://github.com/1eduardosm/logitrack-api/pull/12)

## 13. Funcionalidades adicionais

### Swagger / OpenAPI

Documentação interativa dos endpoints, permitindo realizar requisições diretamente pelo navegador.

http://localhost:3333/docs

### Testes automatizados

O projeto possui seis testes automatizados utilizando JUnit e Mockito.

Os testes abrangem consulta de CEP, respostas inválidas, timeout e regras de negócio dos services de entregas e motoristas.

### Docker

A aplicação e o PostgreSQL são executados em containers, facilitando a configuração e a execução do ambiente.

### Health check

Endpoint para verificar a disponibilidade da conexão com o banco de dados.

    GET /health/database

## 14. Como executar o projeto

### Pré-requisitos

- Git
- Docker Desktop
- Java 21 e Maven para compilação e testes locais

### Clonar o repositório

    git clone https://github.com/1eduardosm/logitrack-api.git
    cd logitrack-api

### Configurar as variáveis de ambiente

No Windows, copie o arquivo de exemplo:

    copy .env.example .env

Configure uma senha para o PostgreSQL no arquivo `.env`.

### Variáveis de ambiente

| Variável | Descrição |
|---|---|
| DB_HOST | Endereço do banco de dados |
| DB_PORT | Porta do PostgreSQL |
| DB_USER | Usuário do banco |
| DB_PASSWORD | Senha do banco |
| DB_NAME | Nome do banco de dados |
| PORT | Porta da aplicação |
| VIACEP_BASE_URL | URL do serviço ViaCEP |

O Docker Compose configura a conexão interna utilizando o serviço postgres na porta 5432.

A senha do banco deve permanecer no arquivo `.env`, que não deve ser enviado ao GitHub.

### Iniciar a aplicação

Com o Docker Desktop aberto:

    docker compose up -d --build

### Verificar os containers

    docker compose ps

### Executar os testes automatizados

    mvn test

### Compilar a aplicação

    mvn clean package

### Acessar a aplicação

- API: http://localhost:3333
- Swagger: http://localhost:3333/docs
- Motoristas: http://localhost:3333/motoristas
- Veículos: http://localhost:3333/veiculos
- Entregas: http://localhost:3333/entregas
- Health check: http://localhost:3333/health/database

### Encerrar a aplicação

    docker compose down

Os dados são mantidos no volume do PostgreSQL.

Para volumes antigos que não possuam a coluna CEP, execute a atualização abaixo, ajustando o usuário e o nome do banco quando necessário:

    docker compose exec postgres psql -U postgres -d logitrack -c "ALTER TABLE entrega ADD COLUMN IF NOT EXISTS cep VARCHAR(8);"

## 15. Resultados dos testes — E3

Testes realizados na versão final da aplicação em 03/12/2026.

| Teste | Resultado esperado | Resultado obtido |
|---|---|---|
| Conexão PostgreSQL | HTTP 200 | Aprovado |
| Listagem de motoristas | HTTP 200 | Aprovado |
| Listagem de veículos | HTTP 200 | Aprovado |
| Consulta de CEP válido | HTTP 200 | Aprovado |
| Consulta de CEP inexistente | HTTP 200, encontrado falso | Aprovado |
| CEP com formato inválido | HTTP 400 | Aprovado |
| Cadastro somente com CEP válido | HTTP 201 | Aprovado |
| Cadastro com CEP inexistente e endereço manual | HTTP 201 | Aprovado |
| Cadastro sem endereço válido | HTTP 400 | Aprovado |
| Correção manual do endereço | HTTP 200 | Aprovado |
| Cadastro com ViaCEP indisponível | HTTP 201 | Aprovado |
| Swagger | Interface disponível | Aprovado |
| Testes automatizados | 6 testes aprovados | Aprovado |

### Resultado dos testes Maven

    Tests run: 6, Failures: 0, Errors: 0, Skipped: 0
    BUILD SUCCESS

A indisponibilidade do ViaCEP foi simulada temporariamente por meio da variável VIACEP_BASE_URL, apontando para um serviço indisponível. A API manteve o cadastro de entregas utilizando o endereço manual.

## 16. Documentação complementar

- [Exemplos de chamadas e respostas da API](docs/exemplos-api.md)
- [Diagrama UML](docs/uml.png)

## 17. Conclusão

A LogiTrack API oferece uma solução para gerenciamento de motoristas, veículos e entregas, utilizando uma arquitetura organizada, persistência de dados e integração externa.

A migração para Java e Spring Boot manteve as funcionalidades existentes e permitiu a utilização de ferramentas como Spring Data JPA, Swagger e testes automatizados.

A carta-desafio foi implementada e validada, garantindo que a indisponibilidade do serviço externo de consulta de CEP não impeça o cadastro de entregas quando um endereço manual estiver disponível.

Projeto desenvolvido para a disciplina de Back-end do curso de Engenharia de Software — SATC.