package br.com.picoledogordin.gordinapp.integracao;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/** Cliente HTTP simples para chamar a API real nos testes de integração. */
class ApiCliente {

    record Resposta(int status, JsonNode corpo) {
        String texto(String campo) {
            return corpo.path(campo).asString();
        }
    }

    private static final JsonMapper JSON = JsonMapper.shared();
    private final HttpClient http = HttpClient.newHttpClient();
    private final String base;
    private String token;

    ApiCliente(int porta) {
        this.base = "http://localhost:" + porta;
    }

    void usarToken(String token) {
        this.token = token;
    }

    Resposta get(String caminho) {
        return enviar(HttpRequest.newBuilder(URI.create(base + caminho)).GET());
    }

    Resposta post(String caminho, String json) {
        return enviar(HttpRequest.newBuilder(URI.create(base + caminho))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json)));
    }

    Resposta put(String caminho, String json) {
        return enviar(HttpRequest.newBuilder(URI.create(base + caminho))
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json)));
    }

    private Resposta enviar(HttpRequest.Builder req) {
        if (token != null) {
            req.header("Authorization", "Bearer " + token);
        }
        try {
            HttpResponse<String> r = http.send(req.build(), HttpResponse.BodyHandlers.ofString());
            JsonNode corpo = r.body() == null || r.body().isBlank() ? JSON.missingNode() : JSON.readTree(r.body());
            return new Resposta(r.statusCode(), corpo);
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }
}
