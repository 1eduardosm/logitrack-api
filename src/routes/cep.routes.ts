import type { FastifyInstance } from 'fastify';
import { z } from 'zod';
import { consultarCep } from '../services/cep.service';

const cepParamsSchema = z.object({
  cep: z.string().regex(/^\d{8}$/, 'CEP deve conter 8 dígitos')
});

export async function cepRoutes(app: FastifyInstance) {
  app.get('/cep/:cep', async (request, reply) => {
    const { cep } = cepParamsSchema.parse(request.params);

    const endereco = await consultarCep(cep);

    if (!endereco) {
      return reply.status(200).send({
        cep,
        encontrado: false,
        endereco: null,
        message: 'CEP não encontrado ou serviço indisponível. Informe o endereço manualmente.'
      });
    }

    return reply.status(200).send({
      cep,
      encontrado: true,
      endereco
    });
  });
}