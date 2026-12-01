package br.infnet.doacoes.api;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/** Guarda quem está logado: cada login gera um token que a CLI manda no cabeçalho Authorization. */
public class Sessoes {
    private final Map<String, Long> usuarioPorToken = new HashMap<>();

    public String abrir(Long usuarioId) {
        String token = UUID.randomUUID().toString();
        usuarioPorToken.put(token, usuarioId);
        return token;
    }

    public Long usuarioDo(String token) {
        return token == null ? null : usuarioPorToken.get(token);
    }

    public void fechar(String token) {
        usuarioPorToken.remove(token);
    }
}
