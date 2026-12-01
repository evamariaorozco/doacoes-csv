package br.infnet.doacoes.cli;

import br.infnet.doacoes.json.Json;

import java.io.IOException;
import java.net.ConnectException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;
import java.util.Map;

/** Faz as chamadas HTTP para a API e devolve a resposta já convertida de JSON. */
public class ClienteApi {
    private final String endereco;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private String token;

    public ClienteApi(String endereco) {
        this.endereco = endereco;
    }

    public void entrar(String token) { this.token = token; }

    public void sair() { this.token = null; }

    @SuppressWarnings("unchecked")
    public Map<String, Object> getObjeto(String caminho) {
        return (Map<String, Object>) enviar("GET", caminho, null);
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> getLista(String caminho) {
        return (List<Map<String, Object>>) enviar("GET", caminho, null);
    }

    public Object post(String caminho, Map<String, ?> corpo) {
        return enviar("POST", caminho, corpo);
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> postObjeto(String caminho, Map<String, ?> corpo) {
        return (Map<String, Object>) enviar("POST", caminho, corpo);
    }

    private Object enviar(String metodo, String caminho, Map<String, ?> corpo) {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(endereco + caminho))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json");
        if (token != null) req.header("Authorization", "Bearer " + token);
        if ("POST".equals(metodo)) {
            req.POST(HttpRequest.BodyPublishers.ofString(Json.escrever(corpo == null ? Map.of() : corpo),
                    StandardCharsets.UTF_8));
        } else {
            req.GET();
        }
        HttpResponse<String> resp;
        try {
            resp = http.send(req.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (ConnectException e) {
            throw new FalhaApi("Não consegui falar com o servidor em " + endereco
                    + ". Ele está rodando? (classe br.infnet.doacoes.api.ServidorApi)");
        } catch (IOException e) {
            throw new FalhaApi("Falha de comunicação com o servidor: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FalhaApi("Operação interrompida.");
        }
        Object json = Json.ler(resp.body());
        if (resp.statusCode() >= 400) {
            String msg = json instanceof Map<?, ?> m && m.get("erro") != null ? m.get("erro").toString() : resp.body();
            throw new FalhaApi(msg);
        }
        return json;
    }

    /** Erro devolvido pela API (a mensagem já vem pronta para mostrar ao usuário). */
    public static class FalhaApi extends RuntimeException {
        public FalhaApi(String mensagem) { super(mensagem); }
    }
}
