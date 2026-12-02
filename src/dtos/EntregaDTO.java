package dtos;

import jakarta.validation.constraints.*;
import java.time.LocalDate;
import entities.Entrega;
import entities.StatusEntrega;

public record EntregaDTO(@NotBlank @Size(min = 3, max = 255) String descricao,
        @NotBlank @Size(min = 3, max = 255) String enderecoDestino,
        @Pattern(regexp = "[0-9]{8}", message = "CEP deve conter 8 dígitos") String cep,
        LocalDate dataEntrega, StatusEntrega status,
        @NotNull @Positive Integer motoristaId, @NotNull @Positive Integer veiculoId) {
    public EntregaDTO {
        if (descricao != null)
            descricao = descricao.trim();
        if (enderecoDestino != null)
            enderecoDestino = enderecoDestino.trim();
        if (cep != null)
            cep = cep.trim();
        if (status == null)
            status = StatusEntrega.PENDENTE;
    }

    public record Response(Integer id, String descricao, String enderecoDestino, String cep, LocalDate dataEntrega,
            StatusEntrega status, Integer motoristaId, Integer veiculoId) {
        public static Response from(Entrega e) {
            return new Response(e.getId(), e.getDescricao(), e.getEnderecoDestino(), e.getCep(), e.getDataEntrega(),
                    e.getStatus(), e.getMotorista().getId(), e.getVeiculo().getId());
        }
    }
}