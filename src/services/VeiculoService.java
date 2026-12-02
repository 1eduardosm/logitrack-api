package services;

import entities.Veiculo;
import dtos.*;
import repositories.*;
import errors.AppError;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Map;

@Service
@Transactional
public class VeiculoService {
    private final VeiculoRepository repo;
    private final EntregaRepository entregas;

    public VeiculoService(VeiculoRepository repo, EntregaRepository entregas) {
        this.repo = repo;
        this.entregas = entregas;
    }

    @Transactional(readOnly = true)
    public PaginaDTO<VeiculoDTO.Response> getAll(int page, int limit, String placa, String modelo, String sortBy,
            String order) {
        var filtro = Consulta.<Veiculo>texto("placa", placa).and(Consulta.texto("modelo", modelo));
        return PaginaDTO.from(repo
                .findAll(filtro,
                        Consulta.pagina(page, limit, sortBy, order, Map.of("id", "id", "placa", "placa", "modelo",
                                "modelo", "capacidade_kg", "capacidadeKg", "ano", "ano")))
                .map(VeiculoDTO.Response::from));
    }

    private Veiculo find(Integer id) {
        Consulta.id(id);
        return repo.findById(id).orElseThrow(() -> new AppError(404, "Veículo não encontrado"));
    }

    @Transactional(readOnly = true)
    public VeiculoDTO.Response getOne(Integer id) {
        return VeiculoDTO.Response.from(find(id));
    }

    public VeiculoDTO.Response create(VeiculoDTO dto) {
        return save(new Veiculo(), dto);
    }

    public VeiculoDTO.Response update(Integer id, VeiculoDTO dto) {
        return save(find(id), dto);
    }

    private VeiculoDTO.Response save(Veiculo v, VeiculoDTO d) {
        v.setPlaca(d.placa());
        v.setModelo(d.modelo());
        v.setCapacidadeKg(d.capacidadeKg());
        v.setAno(d.ano());
        try {
            return VeiculoDTO.Response.from(repo.saveAndFlush(v));
        } catch (DataIntegrityViolationException e) {
            throw new AppError(409, "Placa já cadastrada");
        }
    }

    public void delete(Integer id) {
        Veiculo v = find(id);
        if (entregas.existsByVeiculo_Id(id))
            throw new AppError(409, "Veículo possui entregas vinculadas");
        try {
            repo.delete(v);
            repo.flush();
        } catch (DataIntegrityViolationException e) {
            throw new AppError(409, "Veículo possui entregas vinculadas");
        }
    }
}