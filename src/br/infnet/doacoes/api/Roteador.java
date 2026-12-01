package br.infnet.doacoes.api;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.json.Json;
import br.infnet.doacoes.model.Perfil;
import br.infnet.doacoes.model.RegraNegocioException;
import br.infnet.doacoes.model.Usuario;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Recebe todas as requisições HTTP, encontra a rota certa, confere o login e o perfil
 * e devolve a resposta em JSON. Erros de regra de negócio viram HTTP 422.
 */
public class Roteador implements HttpHandler {

    /** O que uma rota faz: recebe a requisição e devolve o objeto que vira JSON. */
    public interface Acao {
        Object executar(Requisicao req);
    }

    private record Rota(String metodo, String modelo, Pattern padrao, List<String> nomes, Set<Perfil> perfis,
                        boolean publica, int statusSucesso, Acao acao) { }

    /** Use em rotas que qualquer usuário logado pode acessar. */
    public static final Perfil[] QUALQUER_LOGADO = new Perfil[0];

    private final List<Rota> rotas = new ArrayList<>();
    private final BaseDados base;
    private final Sessoes sessoes;

    public Roteador(BaseDados base, Sessoes sessoes) {
        this.base = base;
        this.sessoes = sessoes;
    }

    /** Rota sem login (login e cadastro). Responde 201 quando cria algo. */
    public void publica(String metodo, String caminho, int statusSucesso, Acao acao) {
        adicionar(metodo, caminho, Set.of(), true, statusSucesso, acao);
    }

    /** Consulta: responde 200. */
    public void get(String caminho, Acao acao, Perfil... perfis) {
        adicionar("GET", caminho, Set.of(perfis), false, 200, acao);
    }

    /** Ação que muda algo que já existe (aprovar, cancelar...): responde 200. */
    public void post(String caminho, Acao acao, Perfil... perfis) {
        adicionar("POST", caminho, Set.of(perfis), false, 200, acao);
    }

    /** Ação que cria um registro novo (doação, solicitação...): responde 201 Created. */
    public void criar(String caminho, Acao acao, Perfil... perfis) {
        adicionar("POST", caminho, Set.of(perfis), false, 201, acao);
    }

    /** Transforma "/solicitacoes/{numero}" em uma expressão regular que captura o número. */
    private void adicionar(String metodo, String caminho, Set<Perfil> perfis, boolean publica, int statusSucesso,
                           Acao acao) {
        List<String> nomes = new ArrayList<>();
        Matcher m = Pattern.compile("\\{(\\w+)}").matcher(caminho);
        StringBuilder regex = new StringBuilder();
        int ultimo = 0;
        while (m.find()) {
            regex.append(Pattern.quote(caminho.substring(ultimo, m.start()))).append("([^/]+)");
            nomes.add(m.group(1));
            ultimo = m.end();
        }
        regex.append(Pattern.quote(caminho.substring(ultimo)));
        rotas.add(new Rota(metodo, caminho, Pattern.compile(regex.toString()), nomes, perfis, publica, statusSucesso, acao));
    }

    public List<String> listarRotas() {
        return rotas.stream().map(r -> String.format("%-5s %s", r.metodo(), r.modelo())).toList();
    }

    @Override
    public void handle(HttpExchange troca) throws IOException {
        String metodo = troca.getRequestMethod();
        String caminho = troca.getRequestURI().getPath();
        int status;
        Object resposta;
        try {
            Rota rota = encontrar(metodo, caminho);
            resposta = executar(troca, rota, caminho);
            status = rota.statusSucesso();
        } catch (ErroApi e) {
            status = e.getStatus();
            resposta = erro(e.getMessage());
        } catch (RegraNegocioException e) {
            status = 422; // a requisição está correta, mas a regra de negócio não permite
            resposta = erro(e.getMessage());
        } catch (IllegalArgumentException e) {
            status = 400;
            resposta = erro(e.getMessage());
        } catch (RuntimeException e) {
            status = 500;
            resposta = erro("Erro interno no servidor: " + e.getMessage());
            e.printStackTrace();
        }
        System.out.printf("%s %-45s -> %d%n", metodo, caminho, status);
        enviar(troca, status, resposta);
    }

    /** Procura a primeira rota com o mesmo método e caminho. */
    private Rota encontrar(String metodo, String caminho) {
        boolean caminhoExiste = false;
        for (Rota rota : rotas) {
            if (!rota.padrao().matcher(caminho).matches()) continue;
            caminhoExiste = true;
            if (rota.metodo().equals(metodo)) return rota;
        }
        if (caminhoExiste) throw new ErroApi(405, "Método " + metodo + " não permitido em " + caminho);
        throw new ErroApi(404, "Caminho não encontrado: " + caminho);
    }

    private Object executar(HttpExchange troca, Rota rota, String caminho) throws IOException {
        Matcher m = rota.padrao().matcher(caminho);
        m.matches();
        Map<String, String> params = new HashMap<>();
        for (int i = 0; i < rota.nomes().size(); i++) {
            params.put(rota.nomes().get(i), URLDecoder.decode(m.group(i + 1), StandardCharsets.UTF_8));
        }
        Usuario usuario = rota.publica() ? null : autenticar(troca, rota.perfis());
        return rota.acao().executar(new Requisicao(params, lerConsulta(troca), lerCorpo(troca), usuario));
    }

    private Usuario autenticar(HttpExchange troca, Set<Perfil> perfis) {
        String cabecalho = troca.getRequestHeaders().getFirst("Authorization");
        String token = cabecalho != null && cabecalho.startsWith("Bearer ") ? cabecalho.substring(7) : null;
        Long id = sessoes.usuarioDo(token);
        if (id == null) throw new ErroApi(401, "Faça login para continuar.");
        Usuario usuario = base.buscarUsuario(id).filter(Usuario::isAtivo)
                .orElseThrow(() -> new ErroApi(401, "Usuário não encontrado ou inativo."));
        if (!perfis.isEmpty() && !perfis.contains(usuario.getPerfil())) {
            throw new ErroApi(403, "Seu perfil (" + usuario.getPerfil() + ") não tem acesso a esta função.");
        }
        return usuario;
    }

    private static Map<String, String> lerConsulta(HttpExchange troca) {
        Map<String, String> mapa = new HashMap<>();
        String q = troca.getRequestURI().getRawQuery();
        if (q == null) return mapa;
        for (String par : q.split("&")) {
            String[] kv = par.split("=", 2);
            mapa.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                    kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
        }
        return mapa;
    }

    @SuppressWarnings("unchecked")
    private static Map<String, Object> lerCorpo(HttpExchange troca) throws IOException {
        String texto = new String(troca.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Object json = Json.ler(texto);
        if (json == null) return Map.of();
        if (json instanceof Map<?, ?>) return (Map<String, Object>) json;
        throw new ErroApi(400, "O corpo da requisição deve ser um objeto JSON.");
    }

    private static Map<String, Object> erro(String mensagem) {
        return Map.of("erro", mensagem == null ? "erro desconhecido" : mensagem);
    }

    private static void enviar(HttpExchange troca, int status, Object resposta) throws IOException {
        byte[] bytes = Json.escrever(resposta).getBytes(StandardCharsets.UTF_8);
        troca.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        troca.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = troca.getResponseBody()) {
            out.write(bytes);
        }
    }
}
