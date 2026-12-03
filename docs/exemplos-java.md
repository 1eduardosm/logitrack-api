# Testes e exemplos — LogiTrack Java

Os comandos abaixo são para CMD do Windows. Execute com a aplicação Java iniciada. Use IDs devolvidos pelos cadastros de teste, não IDs de registros reais. As respostas descritas são **esperadas** até a execução e conferência no ambiente local.

```cmd
curl -i http://localhost:3333/health/database
curl -i http://localhost:3333/motoristas
curl -i http://localhost:3333/veiculos
curl -i http://localhost:3333/entregas
curl -i http://localhost:3333/cep/01001000
curl -i http://localhost:3333/cep/00000000
curl -i http://localhost:3333/cep/123
```

Esperado: 200 para as listas e CEP válido/inexistente; 400 para formato inválido. Com ViaCEP disponível, 01001000 deve completar o endereço; se a consulta falhar, `encontrado` é falso.

## Cadastros de exemplo

```cmd
curl -i -X POST http://localhost:3333/motoristas -H "Content-Type: application/json" -d "{\"nome\":\"Motorista Migracao\",\"cpf\":\"52998224725\",\"cnh\":\"87654321099\",\"telefone\":\"48999999999\"}"
curl -i -X POST http://localhost:3333/veiculos -H "Content-Type: application/json" -d "{\"placa\":\"MIG1A23\",\"modelo\":\"Veiculo Migracao\",\"capacidade_kg\":500,\"ano\":2020}"
```

Esperado: 201 quando CPF/CNH e placa forem únicos. Se já existirem, use outros dados válidos de teste.

Para os próximos comandos, substitua `ID_MOTORISTA`, `ID_VEICULO` e `ID_ENTREGA` pelos números retornados, sem aspas nos valores numéricos JSON.

```cmd
curl -i -X POST http://localhost:3333/entregas -H "Content-Type: application/json" -d "{\"descricao\":\"Teste Java\",\"endereco_destino\":\"Rua Manual, 100\",\"cep\":\"01001000\",\"motorista_id\":ID_MOTORISTA,\"veiculo_id\":ID_VEICULO}"
curl -i http://localhost:3333/entregas/ID_ENTREGA
curl -i -X PUT http://localhost:3333/entregas/ID_ENTREGA -H "Content-Type: application/json" -d "{\"descricao\":\"Teste Java\",\"endereco_destino\":\"Rua Corrigida, 200\",\"cep\":\"01001000\",\"status\":\"EM_TRANSITO\",\"motorista_id\":ID_MOTORISTA,\"veiculo_id\":ID_VEICULO}"
curl -i "http://localhost:3333/entregas?page=1&limit=10&status=EM_TRANSITO&sortBy=id&order=asc"
```

Esperado: 201 no cadastro, 200 na consulta e na atualização. O PUT preserva o endereço corrigido manualmente.

## Indisponibilidade do ViaCEP

```cmd
set VIACEP_BASE_URL=http://127.0.0.1:9999
docker compose up -d --force-recreate --no-deps backend
docker compose exec backend printenv VIACEP_BASE_URL
```

Quando o servidor iniciar, repita o POST de entrega com CEP válido e endereço manual. Esperado: 201, preservando o endereço manual. Restaure:

```cmd
set VIACEP_BASE_URL=
docker compose up -d --force-recreate --no-deps backend
```

## Limpeza e testes de exclusão

Exclua apenas as entregas e os demais registros criados especificamente para o teste, na ordem Entregas → Veículos/Motoristas. Antes de excluir a entrega, teste se a exclusão de seu motorista e veículo vinculados retorna 409. Depois da exclusão, os registros de teste sem outras dependências podem retornar 204.

```cmd
curl -i -X DELETE http://localhost:3333/entregas/ID_ENTREGA
curl -i -X DELETE http://localhost:3333/veiculos/ID_VEICULO
curl -i -X DELETE http://localhost:3333/motoristas/ID_MOTORISTA
```

Registre as respostas reais e os resultados de `mvn test` e `docker compose ps` para a entrega.