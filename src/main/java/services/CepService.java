package services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.net.URI;
import java.net.http.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Service
public class CepService {
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(2)).build();
    private final ObjectMapper mapper;
    private final String base;

    public CepService(ObjectMapper mapper, @Value("${viacep.base-url}") String base) {
        this.mapper = mapper;
        this.base = base.replaceAll("/+$", "");
    }

    public String consultarCep(String cep) {
        if (cep == null || !cep.matches("[0-9]{8}"))
            return null;
        try {
            var req = HttpRequest.newBuilder(URI.create(base + "/ws/" + cep + "/json/")).timeout(Duration.ofSeconds(2))
                    .GET().build();
            var future = client.sendAsync(req, HttpResponse.BodyHandlers.ofString());
            HttpResponse<String> resp;
            try {
                resp = future.get(2, TimeUnit.SECONDS);
            } finally {
                if (!future.isDone())
                    future.cancel(true);
            }
            if (resp.statusCode() < 200 || resp.statusCode() >= 300)
                return null;
            JsonNode d = mapper.readTree(resp.body());
            if (d == null || !d.isObject() || d.path("erro").asBoolean(false) || !d.path("cep").isTextual()
                    || !d.path("cep").asText().replaceAll("[^0-9]", "").equals(cep))
                return null;
            String rua = texto(d, "logradouro"), bairro = texto(d, "bairro"), cidade = texto(d, "localidade"),
                    uf = texto(d, "uf");
            if (rua.isEmpty() || cidade.isEmpty() || !uf.matches("[A-Z]{2}"))
                return null;
            String endereco = String.join(", ",
                    List.of(rua, bairro, cidade, uf).stream().filter(s -> !s.isEmpty()).toList());
            return endereco.length() <= 255 ? endereco : null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private static String texto(JsonNode d, String chave) {
        return d.path(chave).isTextual() ? d.path(chave).asText().trim() : "";
    }
}