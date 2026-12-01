package controllers;

import dtos.*;
import entities.StatusEntrega;
import services.MotoristaService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/motoristas")
@Tag(name = "Motoristas")
public class MotoristaController {
    private final MotoristaService service;

    public MotoristaController(MotoristaService service) {
        this.service = service;
    }

    @GetMapping
    public PaginaDTO<MotoristaDTO.Response> getAll(@RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit, @RequestParam(required = false) String nome,
            @RequestParam(defaultValue = "id") String sortBy, @RequestParam(defaultValue = "asc") String order) {
        return service.getAll(page, limit, nome, sortBy, order);
    }

    @GetMapping("/{id}")
    public MotoristaDTO.Response getOne(@PathVariable Integer id) {
        return service.getOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MotoristaDTO.Response create(@Valid @RequestBody MotoristaDTO dto) {
        return service.create(dto);
    }

    @PutMapping("/{id}")
    public MotoristaDTO.Response update(@PathVariable Integer id, @Valid @RequestBody MotoristaDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Integer id) {
        service.delete(id);
    }
}