package br.infnet.doacoes.api;

import br.infnet.doacoes.model.Usuario;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;

/** Dados de uma requisição já separados: parâmetros do caminho, da URL, corpo JSON e usuário logado. */
public class Requisicao {
    private final Map<String, String> caminho;
    private final Map<String, String> consulta;
    private final Map<String, Object> corpo;
    private final Usuario usuario;

    public Requisicao(Map<String, String> caminho, Map<String, String> consulta, Map<String, Object> corpo, Usuario usuario) {
        this.caminho = caminho;
        this.consulta = consulta;
        this.corpo = corpo;
        this.usuario = usuario;
    }

    public Usuario usuario() { return usuario; }

    /** Parâmetro do caminho, por exemplo {numero} em /solicitacoes/{numero}. */
    public String param(String nome) { return caminho.get(nome); }

    public Long paramLong(String nome) {
        try {
            return Long.parseLong(param(nome));
        } catch (NumberFormatException e) {
            throw new ErroApi(400, "Identificador inválido: " + param(nome));
        }
    }

    /** Parâmetro opcional da URL, por exemplo ?categoriaId=1. */
    public String consulta(String nome) {
        String v = consulta.get(nome);
        return v == null || v.isBlank() ? null : v;
    }

    public Long consultaLong(String nome) {
        String v = consulta(nome);
        try {
            return v == null ? null : Long.parseLong(v);
        } catch (NumberFormatException e) {
            throw new ErroApi(400, "Número inválido em " + nome + ": " + v);
        }
    }

    public LocalDate consultaData(String nome, LocalDate padrao) {
        String v = consulta(nome);
        try {
            return v == null ? padrao : LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            throw new ErroApi(400, "Data inválida em " + nome + " (use AAAA-MM-DD): " + v);
        }
    }

    // ---- campos do corpo JSON

    public String texto(String campo) {
        String v = textoOpcional(campo);
        if (v == null) throw new ErroApi(400, "Campo obrigatório: " + campo);
        return v;
    }

    public String textoOpcional(String campo) {
        Object v = corpo.get(campo);
        return v == null || v.toString().isBlank() ? null : v.toString().trim();
    }

    public int inteiro(String campo) {
        Object v = corpo.get(campo);
        if (v instanceof Number n) return n.intValue();
        throw new ErroApi(400, "Campo numérico obrigatório: " + campo);
    }

    public Long longo(String campo) {
        Object v = corpo.get(campo);
        if (v instanceof Number n) return n.longValue();
        throw new ErroApi(400, "Campo numérico obrigatório: " + campo);
    }

    public LocalDate dataOpcional(String campo) {
        String v = textoOpcional(campo);
        try {
            return v == null ? null : LocalDate.parse(v);
        } catch (DateTimeParseException e) {
            throw new ErroApi(400, "Data inválida em " + campo + " (use AAAA-MM-DD): " + v);
        }
    }

    @SuppressWarnings("unchecked")
    public List<Map<String, Object>> listaDeObjetos(String campo) {
        Object v = corpo.get(campo);
        if (v instanceof List<?> lista && lista.stream().allMatch(i -> i instanceof Map)) {
            return (List<Map<String, Object>>) v;
        }
        throw new ErroApi(400, "Campo obrigatório (lista): " + campo);
    }

    public List<String> listaDeTextos(String campo) {
        Object v = corpo.get(campo);
        if (v instanceof List<?> lista) return lista.stream().map(String::valueOf).toList();
        throw new ErroApi(400, "Campo obrigatório (lista): " + campo);
    }
}
