package br.infnet.doacoes.csv;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Conversões de campo para tipos Java, tratando campo vazio como nulo. */
final class Conv {
    private Conv() { }

    static Long longo(String s) { s = CsvUtil.vazioComoNulo(s); return s == null ? null : Long.parseLong(s); }
    static LocalDate data(String s) { s = CsvUtil.vazioComoNulo(s); return s == null ? null : LocalDate.parse(s); }
    static LocalDateTime dataHora(String s) { s = CsvUtil.vazioComoNulo(s); return s == null ? null : LocalDateTime.parse(s); }
    static <E extends Enum<E>> E enumeracao(Class<E> tipo, String s) {
        s = CsvUtil.vazioComoNulo(s);
        return s == null ? null : Enum.valueOf(tipo, s);
    }
}
