package services;

import entities.Motorista;
import dtos.*;
import repositories.*;
import errors.AppError;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;
import java.util.Map;

@Service
@Transactional
public class MotoristaService {
    private final MotoristaRepository repo;
    private final EntregaRepository entregas;

    public MotoristaService(MotoristaRepository repo, EntregaRepository entregas) {
        this.repo = repo;
        this.entregas = entregas;
    }

    @Transactional(readOnly = true)
    public PaginaDTO<MotoristaDTO.Response> getAll(int page, int limit, String nome, String sortBy, String order) {
        return PaginaDTO.from(repo
                .findAll(Consulta.<Motorista>texto("nome", nome),
                        Consulta.pagina(page, limit, sortBy, order, Map.of("id", "id", "nome", "nome")))
                .map(MotoristaDTO.Response::from));
    }

    private Motorista find(Integer id) {
        Consulta.id(id);
        return repo.findById(id).orElseThrow(() -> new AppError(404, "Motorista não encontrado"));
    }

    @Transactional(readOnly = true)
    public MotoristaDTO.Response getOne(Integer id) {
        return MotoristaDTO.Response.from(find(id));
    }

    public MotoristaDTO.Response create(MotoristaDTO dto) {
        return save(new Motorista(), dto);
    }

    public MotoristaDTO.Response update(Integer id, MotoristaDTO dto) {
        return save(find(id), dto);
    }

    private MotoristaDTO.Response save(Motorista m, MotoristaDTO d) {
        if (!validarCPF(d.cpf()))
            throw new AppError(422, "CPF inválido");
        m.setNome(d.nome());
        m.setCpf(d.cpf());
        m.setCnh(d.cnh());
        m.setTelefone(d.telefone());
        try {
            return MotoristaDTO.Response.from(repo.saveAndFlush(m));
        } catch (DataIntegrityViolationException e) {
            throw new AppError(409, "CPF ou CNH já cadastrado");
        }
    }

    public void delete(Integer id) {
        Motorista m = find(id);
        if (entregas.existsByMotorista_Id(id))
            throw new AppError(409, "Motorista possui entregas vinculadas");
        try {
            repo.delete(m);
            repo.flush();
        } catch (DataIntegrityViolationException e) {
            throw new AppError(409, "Motorista possui entregas vinculadas");
        }
    }

    public static boolean validarCPF(String cpf) {
        if (cpf == null || !cpf.matches("[0-9]{11}") || cpf.chars().distinct().count() == 1)
            return false;
        for (int n = 9; n < 11; n++) {
            int soma = 0;
            for (int i = 0; i < n; i++)
                soma += (cpf.charAt(i) - '0') * (n + 1 - i);
            int resto = (soma * 10) % 11;
            if ((resto == 10 ? 0 : resto) != cpf.charAt(n) - '0')
                return false;
        }
        return true;
    }
}