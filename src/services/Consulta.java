package services;

import java.util.Map;
import java.util.Locale;
import errors.AppError;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;

public final class Consulta {
    private Consulta() {
    }

    public static Pageable pagina(int page, int limit, String sortBy, String order, Map<String, String> campos) {
        if (page < 1 || limit < 1 || limit > 100 || !campos.containsKey(sortBy)
                || !(order.equals("asc") || order.equals("desc")))
            throw new AppError(400, "Dados inválidos");
        Sort sort = Sort.by(Sort.Direction.fromString(order), campos.get(sortBy));
        if (!sortBy.equals("id"))
            sort = sort.and(Sort.by("id"));
        return PageRequest.of(page - 1, limit, sort);
    }

    public static void id(Integer id) {
        if (id == null || id < 1)
            throw new AppError(400, "Dados inválidos");
    }

    public static <T> Specification<T> texto(String campo, String valor) {
        return (r, q, b) -> valor == null || valor.isBlank() ? b.conjunction()
                : b.like(b.lower(r.<String>get(campo)), "%" + valor.trim().toLowerCase(Locale.ROOT) + "%");
    }

    public static <T> Specification<T> igual(String campo, Object valor) {
        return (r, q, b) -> valor == null ? b.conjunction() : b.equal(r.get(campo), valor);
    }

    public static <T> Specification<T> relacionado(String campo, Integer id) {
        return (r, q, b) -> id == null ? b.conjunction() : b.equal(r.get(campo).get("id"), id);
    }
}