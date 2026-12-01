package br.infnet.doacoes.api;

import br.infnet.doacoes.model.Perfil;
import br.infnet.doacoes.servico.Servicos;

import java.time.LocalDate;
import java.util.Map;

/** Histórico e relatórios (UC10). */
public final class RotasRelatorio {
    private RotasRelatorio() { }

    public static void registrar(Roteador r, Servicos s, Conversor c) {
        r.get("/relatorios", req -> {
            LocalDate fim = req.consultaData("fim", LocalDate.now());
            LocalDate inicio = req.consultaData("inicio", fim.withDayOfMonth(1));
            if (inicio.isAfter(fim)) throw new ErroApi(400, "A data inicial é depois da data final.");
            return c.relatorio(s.relatorio.gerar(inicio, fim));
        }, Perfil.COORDENADOR);

        r.get("/equipamentos/{codigo}/ciclo", req -> Map.of("codigo", req.param("codigo"),
                "etapas", s.relatorio.cicloDoEquipamento(req.param("codigo"))), Perfil.COORDENADOR);
    }
}
