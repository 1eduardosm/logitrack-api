# Exemplos de chamadas e respostas da API

LogiTrack API — Avaliação E2

URL base: http://localhost:3333

Os exemplos abaixo utilizam dados fictícios para demonstrar
o funcionamento dos endpoints. Os IDs podem variar conforme
os registros existentes no banco de dados.

## 1. Conexão com o banco de dados

### Requisição

```http
GET /health/database
```

### Resposta — 200 OK

```json
{
  "status": "ok",
  "message": "PostgreSQL conectado com sucesso!"
}
```

## 2. Motoristas

### Cadastrar motorista

Requisição:

```http
POST /motoristas
Content-Type: application/json
```

```json
{
  "nome": "Motorista Teste",
  "cpf": "52998224725",
  "cnh": "12345678901",
  "telefone": "48999999999"
}
```

Resposta — 201 Created:

```json
{
  "id": 1,
  "nome": "Motorista Teste",
  "cpf": "52998224725",
  "cnh": "12345678901",
  "telefone": "48999999999"
}
```

### Consultar motorista

Requisição:

```http
GET /motoristas/1
```

Resposta — 200 OK:

```json
{
  "id": 1,
  "nome": "Motorista Teste",
  "cpf": "52998224725",
  "cnh": "12345678901",
  "telefone": "48999999999"
}
```

## 3. Veículos

### Cadastrar veículo

Requisição:

```http
POST /veiculos
Content-Type: application/json
```

```json
{
  "placa": "ABC1D23",
  "modelo": "Volkswagen Gol G6",
  "capacidade_kg": 500,
  "ano": 2013
}
```

Resposta — 201 Created:

```json
{
  "id": 1,
  "placa": "ABC1D23",
  "modelo": "Volkswagen Gol G6",
  "capacidade_kg": 500,
  "ano": 2013
}
```

### Consultar veículo

Requisição:

```http
GET /veiculos/1
```

Resposta — 200 OK:

```json
{
  "id": 1,
  "placa": "ABC1D23",
  "modelo": "Volkswagen Gol G6",
  "capacidade_kg": 500,
  "ano": 2013
}
```

## 4. Entregas

### Cadastrar entrega

Requisição:

```http
POST /entregas
Content-Type: application/json
```

```json
{
  "descricao": "Teste final",
  "endereco_destino": "Ararangua SC",
  "motorista_id": 1,
  "veiculo_id": 1
}
```

Resposta — 201 Created:

```json
{
  "id": 4,
  "descricao": "Teste final",
  "endereco_destino": "Ararangua SC",
  "data_entrega": null,
  "status": "PENDENTE",
  "motorista_id": 1,
  "veiculo_id": 1
}
```

### Atualizar entrega

Requisição:

```http
PUT /entregas/4
Content-Type: application/json
```

```json
{
  "descricao": "Teste atualizado",
  "endereco_destino": "Ararangua SC",
  "status": "EM_TRANSITO",
  "motorista_id": 1,
  "veiculo_id": 1
}
```

Resposta — 200 OK:

```json
{
  "id": 4,
  "descricao": "Teste atualizado",
  "endereco_destino": "Ararangua SC",
  "data_entrega": null,
  "status": "EM_TRANSITO",
  "motorista_id": 1,
  "veiculo_id": 1
}
```

### Excluir entrega

Requisição:

```http
DELETE /entregas/4
```

Resposta:

```http
204 No Content
```

A resposta não possui corpo.

## 5. Paginação, filtros e ordenação

Requisição:

```http
GET /entregas?page=1&limit=10&status=PENDENTE&sortBy=id&order=asc
```

Exemplo de resposta — 200 OK:

```json
{
  "data": [
    {
      "id": 1,
      "descricao": "Entrega Teste",
      "endereco_destino": "Endereco Teste",
      "data_entrega": null,
      "status": "PENDENTE",
      "motorista_id": 1,
      "veiculo_id": 1
    }
  ],
  "pagination": {
    "page": 1,
    "limit": 10,
    "total": 1,
    "totalPages": 1
  }
}
```

## 6. Exemplos de tratamento de erros

### Dados inválidos — 400 Bad Request

Requisição:

```http
GET /veiculos/0
```

A API rejeita identificadores que não sejam positivos,
retornando uma mensagem de dados inválidos e os detalhes
da validação.

### Registro inexistente — 404 Not Found

Requisição:

```http
GET /entregas/99999
```

Resposta:

```json
{
  "status": "error",
  "message": "Entrega não encontrada"
}
```

### Placa duplicada — 409 Conflict

Requisição:

```http
POST /veiculos
Content-Type: application/json
```

```json
{
  "placa": "ABC1D23",
  "modelo": "Volkswagen Gol G6",
  "capacidade_kg": 500,
  "ano": 2013
}
```

Considerando que a placa já esteja cadastrada:

```json
{
  "status": "error",
  "message": "Placa já cadastrada"
}
```

### Relacionamento inválido — 409 Conflict

Requisição:

```http
POST /entregas
Content-Type: application/json
```

```json
{
  "descricao": "Entrega teste",
  "endereco_destino": "Ararangua SC",
  "motorista_id": 99999,
  "veiculo_id": 1
}
```

Considerando que o motorista não exista:

```json
{
  "status": "error",
  "message": "Motorista ou veículo não encontrado"
}
```

## 7. Resultado dos testes de Entregas

| Operação | Código HTTP |
|----------|-------------|
| Listar entregas | 200 OK |
| Consultar entrega | 200 OK |
| Cadastrar entrega | 201 Created |
| Atualizar entrega | 200 OK |
| Excluir entrega | 204 No Content |

Os cinco endpoints de Entregas foram testados localmente,
com integração ao PostgreSQL e execução pelo Docker Compose.