package dtos;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.Locale;
import entities.Veiculo;

public record VeiculoDTO(
        @NotNull @Pattern(regexp = "(?:[A-Z]{3}[0-9]{4}|[A-Z]{3}[0-9][A-Z][0-9]{2})", message = "Formato de placa inválido") String placa,
        @NotBlank @Size(max = 100) String modelo,
        @NotNull @DecimalMin("0.01") @DecimalMax("99999999.99") BigDecimal capacidadeKg,
        @NotNull @Min(1900) @Max(2100) Integer ano) {
    public VeiculoDTO {
        if (placa != null)
            placa = placa.trim().toUpperCase(Locale.ROOT);
        if (modelo != null)
            modelo = modelo.trim();
    }

    public record Response(Integer id, String placa, String modelo, BigDecimal capacidadeKg, Integer ano) {
        public static Response from(Veiculo v) {
            return new Response(v.getId(), v.getPlaca(), v.getModelo(), v.getCapacidadeKg(), v.getAno());
        }
    }
}