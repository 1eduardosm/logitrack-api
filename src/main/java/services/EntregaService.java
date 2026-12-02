package services;

import entities.*;
import dtos.*;
import repositories.*;
import errors.AppError;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;

@Service
@Transactional
public class EntregaService {
    private final EntregaRepository repo;
    private final MotoristaRepository motoristas;
    private final VeiculoRepository veiculos;
    private final CepService cep;

    public EntregaService(EntregaRepository repo, MotoristaRepository motoristas, VeiculoRepository veiculos,
            CepService cep) {
        this.repo = repo;
        this.motoristas = motoristas;
        this.veiculos = veiculos;
        this.cep = cep;
    }

    @Transactional(readOnly = true)
    public PaginaDTO<EntregaDTO.Response> getAll(int page, int limit, StatusEntrega status, Integer motoristaId,
            Integer veiculoId, String sortBy, String order) {
        if (motoristaId != null)
            Consulta.id(motoristaId);
        if (veiculoId != null)
            Consulta.id(veiculoId);
        var filtro = Consulta.<Entrega>igual("status", status).and(Consulta.relacionado("motorista", motoristaId))
                .and(Consulta.relacionado("veiculo", veiculoId));
        return PaginaDTO.from(repo
                .findAll(filtro,
                        Consulta.pagina(page, limit, sortBy, order,
                                Map.of("id", "id", "status", "status", "data_entrega", "dataEntrega")))
                .map(EntregaDTO.Response::from));
    }

    private Entrega find(Integer id) {
        Consulta.id(id);
        return repo.findById(id).orElseThrow(() -> new AppError(404, "Entrega não encontrada"));
    }

    @Transactional(readOnly = true)
    public EntregaDTO.Response getOne(Integer id) {
        return EntregaDTO.Response.from(find(id));
    }

    public EntregaDTO.Response create(EntregaDTO d) {
    String endereco = null;

        if (d.cep() != null && !d.cep().isBlank()) {
           endereco = cep.consultarCep(d.cep());
        }

        if (endereco == null || endereco.isBlank()) {
            endereco = d.enderecoDestino();
        }

        if (endereco == null || endereco.isBlank()) {
            throw new AppError(400, "Informe um CEP válido ou um endereço manual");
        }

        return save(new Entrega(), d, endereco);
    }

    public EntregaDTO.Response update(Integer id, EntregaDTO d) {
        return save(find(id), d, d.enderecoDestino());
    }

    private EntregaDTO.Response save(Entrega e, EntregaDTO d, String endereco) {
        if (endereco == null || endereco.isBlank()) {
           throw new AppError(400, "Endereço de destino obrigatório");
        }
        e.setMotorista(motoristas.findById(d.motoristaId())
                .orElseThrow(() -> new AppError(409, "Motorista ou veículo não encontrado")));
        e.setVeiculo(veiculos.findById(d.veiculoId())
                .orElseThrow(() -> new AppError(409, "Motorista ou veículo não encontrado")));
        e.setDescricao(d.descricao());
        e.setEnderecoDestino(endereco);
        e.setCep(d.cep());
        e.setDataEntrega(d.dataEntrega());
        e.setStatus(d.status());
        return EntregaDTO.Response.from(repo.saveAndFlush(e));
    }

    public void delete(Integer id) {
        repo.delete(find(id));
        repo.flush();
    }
}