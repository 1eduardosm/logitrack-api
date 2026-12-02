package controllers;

import services.CepService;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import java.util.List;
import org.springframework.web.bind.annotation.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

@RestController
@Tag(name = "CEP")
public class CepController {
    private final CepService service;

    public CepController(CepService service) {
        this.service = service;
    }

    public record Resultado(String cep, boolean encontrado, String endereco,
            @JsonInclude(JsonInclude.Include.NON_NULL) String message) {
    }

    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Endereço encontrado ou fallback", content = @io.swagger.v3.oas.annotations.media.Content(mediaType = "application/json", schema = @Schema(implementation = Resultado.class)))
    @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Formato de CEP inválido")
    @GetMapping("/cep/{cep}")
    public ResponseEntity<?> consultar(@PathVariable @Schema(example = "01001000") String cep) {
        if (!cep.matches("[0-9]{8}"))
            return ResponseEntity.badRequest().body(Map.of("status", "error", "message", "Dados inválidos", "details",
                    List.of(Map.of("campo", "cep", "mensagem", "CEP deve conter 8 dígitos"))));
        String endereco = service.consultarCep(cep);
        return ResponseEntity.ok(new Resultado(cep, endereco != null, endereco,
                endereco == null ? "CEP não encontrado ou serviço indisponível. Informe o endereço manualmente."
                        : null));
    }
}