package dtos;

import java.util.List;
import org.springframework.data.domain.Page;
import com.fasterxml.jackson.annotation.JsonProperty;

public record PaginaDTO<T>(List<T> data, Pagination pagination) {
    public record Pagination(int page, int limit, long total, @JsonProperty("totalPages") int totalPages) {
    }

    public static <T> PaginaDTO<T> from(Page<T> p) {
        return new PaginaDTO<>(p.getContent(),
                new Pagination(p.getNumber() + 1, p.getSize(), p.getTotalElements(), p.getTotalPages()));
    }
}