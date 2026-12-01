package dtos;

import jakarta.validation.constraints.*;
import entities.Motorista;

public record MotoristaDTO(@NotBlank @Size(min = 3, max = 100) String nome,
        @NotNull @Pattern(regexp = "[0-9]{11}", message = "CPF deve conter 11 dígitos") String cpf,
        @NotBlank @Size(max = 20) String cnh, @Size(max = 20) String telefone) {
    public MotoristaDTO {
        if (nome != null)
            nome = nome.trim();
        if (cnh != null)
            cnh = cnh.trim();
        if (telefone != null)
            telefone = telefone.trim();
    }

    public record Response(Integer id, String nome, String cpf, String cnh, String telefone) {
        public static Response from(Motorista m) {
            return new Response(m.getId(), m.getNome(), m.getCpf(), m.getCnh(), m.getTelefone());
        }
    }
}