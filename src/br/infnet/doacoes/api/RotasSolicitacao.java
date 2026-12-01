package br.infnet.doacoes.api;

import br.infnet.doacoes.model.*;
import br.infnet.doacoes.servico.PedidoItem;
import br.infnet.doacoes.servico.Servicos;

import java.time.LocalDate;
import java.util.*;

/** Solicitação (UC06), análise (UC08), entrega (UC09) e lista de espera (UC16). */
public final class RotasSolicitacao {
    private static final Perfil BEN = Perfil.BENEFICIARIO, INST = Perfil.INSTITUICAO_PARCEIRA, COORD = Perfil.COORDENADOR;

    private RotasSolicitacao() { }

    public static void registrar(Roteador r, Servicos s, Conversor c) {
        // ---- solicitante
        r.post("/solicitacoes/verificacao", req -> {
            List<Map<String, Object>> faltas = new ArrayList<>();
            s.solicitacao.verificarFaltas(pedidos(req)).forEach((cat, falta) -> faltas.add(Map.of(
                    "categoriaId", cat, "categoria", s.base.categoria(cat).getNome(), "falta", falta,
                    "disponiveis", s.base.contarDisponiveis(cat))));
            return Map.of("faltas", faltas, "possuiSolicitacaoEmAberto",
                    s.solicitacao.possuiSolicitacaoEmAberto(req.usuario().getId()));
        }, BEN, INST);

        r.criar("/solicitacoes", req -> c.solicitacao(
                s.solicitacao.solicitar(req.usuario().getId(), req.texto("justificativa"), pedidos(req))), BEN, INST);

        r.get("/solicitacoes/minhas", req -> c.lista(s.solicitacao.listarPorSolicitante(req.usuario().getId()),
                c::solicitacao), BEN, INST);

        // ---- coordenador
        r.get("/solicitacoes/pendentes", req -> c.lista(s.solicitacao.listarPendentes(), c::solicitacao), COORD);

        r.get("/solicitacoes/aprovadas", req -> c.lista(s.solicitacao.listarAprovadas(), c::solicitacao), COORD);

        r.get("/solicitacoes/{numero}", req -> {
            Solicitacao sol = s.base.solicitacao(req.param("numero"));
            if (req.usuario().getPerfil() != COORD && !sol.getSolicitanteId().equals(req.usuario().getId())) {
                throw new ErroApi(403, "Esta solicitação é de outro solicitante.");
            }
            return c.solicitacao(sol);
        }, BEN, INST, COORD);

        r.post("/solicitacoes/{numero}/analise", req -> {
            Map<Long, Integer> aprovadas = new HashMap<>();
            for (Map<String, Object> item : req.listaDeObjetos("aprovadas")) {
                aprovadas.put(numero(item, "categoriaId").longValue(), numero(item, "quantidade").intValue());
            }
            return c.solicitacao(s.solicitacao.analisar(req.param("numero"), req.usuario().getId(), aprovadas,
                    req.textoOpcional("motivo")));
        }, COORD);

        r.post("/solicitacoes/{numero}/recusa", req -> c.solicitacao(
                s.solicitacao.recusar(req.param("numero"), req.usuario().getId(), req.texto("motivo"))), COORD);

        r.get("/solicitacoes/{numero}/reservados", req -> c.lista(
                s.solicitacao.listarReservados(req.param("numero")), c::equipamento), COORD);

        r.criar("/solicitacoes/{numero}/entregas", req -> {
            LocalDate data = req.dataOpcional("dataEntrega");
            return c.entrega(s.solicitacao.registrarEntrega(req.param("numero"), req.usuario().getId(),
                    req.listaDeTextos("equipamentos"), data == null ? LocalDate.now() : data, req.texto("nomeRecebedor")));
        }, COORD);

        r.post("/solicitacoes/{numero}/cancelamento-saldo", req -> c.solicitacao(
                s.solicitacao.cancelarSaldo(req.param("numero"), req.usuario().getId(), req.texto("motivo"))), COORD);

        // ---- lista de espera
        r.criar("/lista-espera", req -> c.espera(s.listaEspera.inscrever(req.usuario().getId(),
                req.longo("categoriaId"), req.inteiro("quantidade"))), BEN, INST);

        r.get("/lista-espera/minhas", req -> c.lista(s.listaEspera.listarDoSolicitante(req.usuario().getId()),
                c::espera), BEN, INST);

        r.post("/lista-espera/{id}/cancelamento", req -> {
            s.listaEspera.cancelar(req.paramLong("id"), req.usuario().getId());
            return Map.of("cancelada", req.paramLong("id"));
        }, BEN, INST);

        r.get("/lista-espera", req -> {
            Long categoria = req.consultaLong("categoriaId");
            if (categoria == null) throw new ErroApi(400, "Informe ?categoriaId=");
            return c.lista(s.listaEspera.listarAguardando(categoria), c::espera);
        }, COORD);
    }

    private static List<PedidoItem> pedidos(Requisicao req) {
        return req.listaDeObjetos("itens").stream()
                .map(m -> new PedidoItem(numero(m, "categoriaId").longValue(), numero(m, "quantidade").intValue()))
                .toList();
    }

    private static Number numero(Map<String, Object> m, String campo) {
        if (m.get(campo) instanceof Number n) return n;
        throw new ErroApi(400, "Campo numérico obrigatório em cada item: " + campo);
    }
}
