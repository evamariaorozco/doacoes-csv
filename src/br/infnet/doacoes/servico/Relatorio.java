package br.infnet.doacoes.servico;

import java.time.LocalDate;
import java.util.Map;

/** Resultado consolidado do UC10. Calculado sob demanda, não é armazenado. */
public record Relatorio(LocalDate inicio, LocalDate fim, long doacoesRecebidas, long itensRecebidos,
                        long itensDescartados, long equipamentosCatalogados, long equipamentosEntregues,
                        Map<String, Long> entregasPorSolicitante) {
    public boolean vazio() {
        return doacoesRecebidas + itensDescartados + equipamentosCatalogados + equipamentosEntregues == 0;
    }
}
