package services;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CepServiceTest {
    @Test
    void enderecoValido() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/ws/01001000/json/", exchange -> {
            byte[] body = "{\"cep\":\"01001-000\",\"logradouro\":\"Praça da Sé\",\"bairro\":\"Sé\",\"localidade\":\"São Paulo\",\"uf\":\"SP\"}"
                    .getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        try {
            var cep = new CepService(new ObjectMapper(), "http://127.0.0.1:" + server.getAddress().getPort());
            assertEquals("Praça da Sé, Sé, São Paulo, SP", cep.consultarCep("01001000"));
            assertNull(cep.consultarCep("123"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void respostaInvalida() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            byte[] body = "{\"erro\":true}".getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, body.length);
            try (var out = exchange.getResponseBody()) {
                out.write(body);
            }
        });
        server.start();
        try {
            assertNull(new CepService(new ObjectMapper(), "http://127.0.0.1:" + server.getAddress().getPort())
                    .consultarCep("00000000"));
        } finally {
            server.stop(0);
        }
    }

    @Test
    void timeout() throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            try {
                Thread.sleep(3000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            } finally {
                exchange.close();
            }
        });
        server.start();
        try {
            assertNull(new CepService(new ObjectMapper(), "http://127.0.0.1:" + server.getAddress().getPort())
                    .consultarCep("01001000"));
        } finally {
            server.stop(0);
        }
    }
}