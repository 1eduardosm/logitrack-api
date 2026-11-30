import Fastify from 'fastify';
import swagger from '@fastify/swagger';
import swaggerUI from '@fastify/swagger-ui';
import { resolve } from 'node:path';

import { pool } from './config/database';
import { ZodError } from 'zod';
import { AppError } from './errors/app-error';
import { motoristasRoutes } from './routes/motoristas.routes';
import { veiculosRoutes } from './routes/veiculos.routes';
import { entregasRoutes } from './routes/entregas.routes';
import { cepRoutes } from './routes/cep.routes';

export const app = Fastify({
  logger: true
});

// Documentação Swagger
app.register(swagger, {
  mode: 'static',
  specification: {
    path: resolve(process.cwd(), 'docs/openapi.json'),
    baseDir: resolve(process.cwd(), 'docs')
  }
});

app.register(swaggerUI, {
  routePrefix: '/docs',
  uiConfig: {
    docExpansion: 'list',
    deepLinking: true,
    displayRequestDuration: true
  }
});

// Verificação do banco de dados
app.get('/health/database', async (request, reply) => {
  try {
    await pool.query('SELECT 1');

    return {
      status: 'ok',
      message: 'PostgreSQL conectado com sucesso!'
    };
  } catch (error) {
    app.log.error(error);

    return reply.status(503).send({
      status: 'error',
      message: 'Banco de dados indisponível'
    });
  }
});

// Rotas da API
app.register(motoristasRoutes);
app.register(veiculosRoutes);
app.register(entregasRoutes);
app.register(cepRoutes);

// Tratamento de erros
app.setErrorHandler((error, request, reply) => {
  if (error instanceof ZodError) {
    return reply.status(400).send({
      status: 'error',
      message: 'Dados inválidos',
      details: error.issues.map(issue => ({
        campo: issue.path.join('.'),
        mensagem: issue.message
      }))
    });
  }

  if (error instanceof AppError) {
    return reply.status(error.statusCode).send({
      status: 'error',
      message: error.message
    });
  }

  request.log.error(error);

  return reply.status(500).send({
    status: 'error',
    message: 'Erro interno do servidor'
  });
});