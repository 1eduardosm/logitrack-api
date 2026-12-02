package errors;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.*;
import java.sql.SQLException;

@RestControllerAdvice
public class ErrorHandler {
    private ResponseEntity<Map<String, Object>> error(int code, String message) {
        return ResponseEntity.status(code).body(Map.of("status", "error", "message", message));
    }

    @ExceptionHandler(AppError.class)
    public ResponseEntity<Map<String, Object>> app(AppError e) {
        return error(e.getStatus(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> validation(MethodArgumentNotValidException e) {
        var details = e.getBindingResult().getFieldErrors().stream()
                .map(f -> Map.of("campo", f.getField().replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT),
                        "mensagem", Objects.toString(f.getDefaultMessage(), "Valor inválido")))
                .toList();
        return ResponseEntity.badRequest()
                .body(Map.of("status", "error", "message", "Dados inválidos", "details", details));
    }

    @ExceptionHandler({ HandlerMethodValidationException.class, MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class, MissingServletRequestParameterException.class,
            ConstraintViolationException.class })
    public ResponseEntity<Map<String, Object>> bad(Exception e) {
        return error(400, "Dados inválidos");
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> database(DataIntegrityViolationException e) {
        for (Throwable t = e; t != null; t = t.getCause())
            if (t instanceof SQLException s) {
                if ("23505".equals(s.getSQLState()))
                    return error(409, "Registro já cadastrado");
                if ("23503".equals(s.getSQLState()))
                    return error(409, "Violação de integridade referencial");
                if ("23514".equals(s.getSQLState()))
                    return error(422, "Dados violam uma regra de negócio");
            }
        return error(500, "Erro interno do servidor");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, Object>> missing(NoResourceFoundException e) {
        return error(404, "Rota não encontrada");
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> other(Exception e) {
        if (e instanceof org.springframework.web.ErrorResponse r)
            return error(r.getStatusCode().value(), Objects.toString(r.getBody().getDetail(), "Erro na requisição"));
        org.slf4j.LoggerFactory.getLogger(ErrorHandler.class).error("Erro inesperado", e);
        return error(500, "Erro interno do servidor");
    }
}