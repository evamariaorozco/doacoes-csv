package br.infnet.doacoes.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Funções de impressão: títulos, mensagens e tabelas alinhadas. */
public final class Tela {
    private Tela() { }

    public static void titulo(String texto) {
        System.out.println();
        System.out.println("=== " + texto + " ===");
    }

    public static void ok(String texto) { System.out.println("  ✔ " + texto); }

    public static void erro(String texto) { System.out.println("  ✖ " + texto); }

    public static void info(String texto) { System.out.println("  " + texto); }

    /** Imprime uma tabela com colunas alinhadas pelo maior valor de cada coluna. */
    public static void tabela(List<String> cabecalho, List<List<String>> linhas) {
        if (linhas.isEmpty()) {
            info("(nenhum registro)");
            return;
        }
        int[] larg = new int[cabecalho.size()];
        for (int i = 0; i < larg.length; i++) larg[i] = cabecalho.get(i).length();
        for (List<String> l : linhas) {
            for (int i = 0; i < larg.length; i++) larg[i] = Math.min(40, Math.max(larg[i], l.get(i).length()));
        }
        StringBuilder sep = new StringBuilder("  ");
        for (int w : larg) sep.append("-".repeat(w)).append("  ");
        System.out.println(formatar(cabecalho, larg));
        System.out.println(sep.toString().stripTrailing());
        for (List<String> l : linhas) System.out.println(formatar(l, larg));
    }

    private static String formatar(List<String> valores, int[] larg) {
        StringBuilder sb = new StringBuilder("  ");
        for (int i = 0; i < larg.length; i++) {
            String v = valores.get(i);
            if (v.length() > larg[i]) v = v.substring(0, larg[i] - 1) + "…";
            sb.append(String.format("%-" + larg[i] + "s  ", v));
        }
        return sb.toString().stripTrailing();
    }

    // ---- leitura dos campos que vêm do JSON

    public static String txt(Map<String, Object> m, String campo) {
        Object v = m.get(campo);
        if (v == null) return "-";
        String s = v.toString();
        if (s.matches("\\d{4}-\\d{2}-\\d{2}T.*")) s = s.substring(0, 16).replace('T', ' '); // data e hora
        return s;
    }

    public static long num(Map<String, Object> m, String campo) {
        return m.get(campo) instanceof Number n ? n.longValue() : 0;
    }

    @SuppressWarnings("unchecked")
    public static List<Map<String, Object>> lista(Map<String, Object> m, String campo) {
        Object v = m.get(campo);
        return v instanceof List<?> l ? (List<Map<String, Object>>) l : new ArrayList<>();
    }

    /** Deixa os status do sistema mais legíveis: PENDENTE_APROVACAO -> pendente aprovacao. */
    public static String status(Object valor) {
        return valor == null ? "-" : valor.toString().toLowerCase().replace('_', ' ');
    }
}
