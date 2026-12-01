package controllers;

import dtos.*;
import entities.StatusEntrega;
import services.EntregaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/entregas")
@Tag(name = "Entregas")
public class EntregaController {
    private final EntregaService service;

    public EntregaController(EntregaService service) {
        this.service = service;
    }

    @GetMapping
    public PaginaDTO<EntregaDTO.Response> getAll(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit, @RequestParam(required = false) StatusEntrega status,
            @RequestParam(name = "motorista_id", required = false) Integer motoristaId,
            @RequestParam(name = "veiculo_id", required = false) Integer veiculoId,
            @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String order) {
        return service.getAll(page, limit, status, motoristaId, veiculoId, sortBy, order);
    }

    @GetMapping("/{id}")
    public EntregaDTO.Response getOne(@PathVariable Integer id) {
        return service.getOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EntregaDTO.Response create(@Valid @RequestBody EntregaDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public EntregaDTO.Response update(@PathVariable Integer id, @Valid @RequestBody EntregaDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}