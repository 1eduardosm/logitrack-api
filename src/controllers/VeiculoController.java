package controllers;

import dtos.*;
import entities.StatusEntrega;
import services.VeiculoService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/veiculos")
@Tag(name = "Veiculos")
public class VeiculoController {
    private final VeiculoService service;

    public VeiculoController(VeiculoService service) {
        this.service = service;
    }

    @GetMapping
    public PaginaDTO<VeiculoDTO.Response> getAll(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit, @RequestParam(required = false) String placa,
            @RequestParam(required = false) String modelo, @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String order) {
        return service.getAll(page, limit, placa, modelo, sortBy, order);
    }

    @GetMapping("/{id}")
    public VeiculoDTO.Response getOne(@PathVariable Integer id) {
        return service.getOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VeiculoDTO.Response create(@Valid @RequestBody VeiculoDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public VeiculoDTO.Response update(@PathVariable Integer id, @Valid @RequestBody VeiculoDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}