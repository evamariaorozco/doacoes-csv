package br.infnet.doacoes.json;

import java.time.temporal.Temporal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Leitura e escrita de JSON sem bibliotecas externas.
 * Objeto JSON vira Map, lista vira List, número inteiro vira Long,
 * número com casas decimais vira Double, true/false vira Boolean.
 */
public final class Json {
    private final String texto;
    private int pos;

    private Json(String texto) {
        this.texto = texto;
    }

    // ------------------------------------------------------------ escrita

    public static String escrever(Object valor) {
        StringBuilder sb = new StringBuilder();
        escrever(valor, sb);
        return sb.toString();
    }

    private static void escrever(Object valor, StringBuilder sb) {
        if (valor == null) {
            sb.append("null");
        } else if (valor instanceof Map<?, ?> mapa) {
            sb.append('{');
            boolean primeiro = true;
            for (Map.Entry<?, ?> e : mapa.entrySet()) {
                if (!primeiro) sb.append(',');
                primeiro = false;
                escreverTexto(String.valueOf(e.getKey()), sb);
                sb.append(':');
                escrever(e.getValue(), sb);
            }
            sb.append('}');
        } else if (valor instanceof Collection<?> lista) {
            sb.append('[');
            boolean primeiro = true;
            for (Object item : lista) {
                if (!primeiro) sb.append(',');
                primeiro = false;
                escrever(item, sb);
            }
            sb.append(']');
        } else if (valor instanceof Number || valor instanceof Boolean) {
            sb.append(valor);
        } else if (valor instanceof Enum<?> e) {
            escreverTexto(e.name(), sb);
        } else if (valor instanceof Temporal) {
            escreverTexto(valor.toString(), sb); // LocalDate e LocalDateTime no formato ISO
        } else {
            escreverTexto(valor.toString(), sb);
        }
    }

    private static void escreverTexto(String s, StringBuilder sb) {
        sb.append('"');
        for (char c : s.toCharArray()) {
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
                }
            }
        }
        sb.append('"');
    }

    // ------------------------------------------------------------ leitura

    public static Object ler(String texto) {
        if (texto == null || texto.isBlank()) return null;
        Json leitor = new Json(texto);
        Object valor = leitor.valor();
        leitor.pularEspacos();
        if (leitor.pos != texto.length()) throw leitor.erro("conteúdo depois do fim do JSON");
        return valor;
    }

    private Object valor() {
        pularEspacos();
        if (pos >= texto.length()) throw erro("JSON incompleto");
        char c = texto.charAt(pos);
        if (c == '{') return objeto();
        if (c == '[') return lista();
        if (c == '"') return texto();
        if (texto.startsWith("true", pos)) { pos += 4; return Boolean.TRUE; }
        if (texto.startsWith("false", pos)) { pos += 5; return Boolean.FALSE; }
        if (texto.startsWith("null", pos)) { pos += 4; return null; }
        return numero();
    }

    private Map<String, Object> objeto() {
        Map<String, Object> mapa = new LinkedHashMap<>();
        pos++; // {
        pularEspacos();
        if (proximo('}')) return mapa;
        do {
            pularEspacos();
            String chave = texto();
            pularEspacos();
            if (!proximo(':')) throw erro("esperava ':'");
            mapa.put(chave, valor());
            pularEspacos();
        } while (proximo(','));
        if (!proximo('}')) throw erro("esperava '}'");
        return mapa;
    }

    private List<Object> lista() {
        List<Object> lista = new ArrayList<>();
        pos++; // [
        pularEspacos();
        if (proximo(']')) return lista;
        do {
            lista.add(valor());
            pularEspacos();
        } while (proximo(','));
        if (!proximo(']')) throw erro("esperava ']'");
        return lista;
    }

    private String texto() {
        if (!proximo('"')) throw erro("esperava '\"'");
        StringBuilder sb = new StringBuilder();
        while (pos < texto.length()) {
            char c = texto.charAt(pos++);
            if (c == '"') return sb.toString();
            if (c == '\\') {
                char e = texto.charAt(pos++);
                switch (e) {
                    case 'n' -> sb.append('\n');
                    case 'r' -> sb.append('\r');
                    case 't' -> sb.append('\t');
                    case 'u' -> {
                        sb.append((char) Integer.parseInt(texto.substring(pos, pos + 4), 16));
                        pos += 4;
                    }
                    default -> sb.append(e); // \" \\ \/
                }
            } else {
                sb.append(c);
            }
        }
        throw erro("texto sem fechar aspas");
    }

    private Object numero() {
        int inicio = pos;
        while (pos < texto.length() && "+-0123456789.eE".indexOf(texto.charAt(pos)) >= 0) pos++;
        String n = texto.substring(inicio, pos);
        if (n.isEmpty()) throw erro("valor inválido");
        try {
            return n.contains(".") || n.contains("e") || n.contains("E") ? (Object) Double.parseDouble(n) : (Object) Long.parseLong(n);
        } catch (NumberFormatException ex) {
            throw erro("número inválido: " + n);
        }
    }

    private boolean proximo(char c) {
        if (pos < texto.length() && texto.charAt(pos) == c) {
            pos++;
            return true;
        }
        return false;
    }

    private void pularEspacos() {
        while (pos < texto.length() && Character.isWhitespace(texto.charAt(pos))) pos++;
    }

    private IllegalArgumentException erro(String msg) {
        return new IllegalArgumentException("JSON inválido na posição " + pos + ": " + msg);
    }
}
