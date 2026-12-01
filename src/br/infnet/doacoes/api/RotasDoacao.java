package br.infnet.doacoes.api;

import br.infnet.doacoes.model.*;
import br.infnet.doacoes.servico.DadosCatalogacao;
import br.infnet.doacoes.servico.DadosItemDoacao;
import br.infnet.doacoes.servico.Servicos;

import java.util.List;
import java.util.Map;

/** Doação (UC01), triagem (UC02), descarte (UC03) e catalogação (UC04). */
public final class RotasDoacao {
    private RotasDoacao() { }

    public static void registrar(Roteador r, Servicos s, Conversor c) {
        r.criar("/doacoes", req -> {
            Usuario u = req.usuario();
            Long doadorId;
            Long voluntarioId = null;
            if (u.getPerfil() == Perfil.DOADOR) {
                doadorId = u.getId();
            } else { // voluntário registrando no balcão (UC01 - A2)
                String email = req.texto("doadorEmail");
                doadorId = s.base.buscarUsuarioPorEmail(email).filter(x -> x instanceof Doador)
                        .orElseThrow(() -> new ErroApi(404, "Nenhum doador com o e-mail " + email)).getId();
                voluntarioId = u.getId();
            }
            List<DadosItemDoacao> itens = req.listaDeObjetos("itens").stream().map(RotasDoacao::item).toList();
            return c.doacao(s.doacao.registrarDoacao(doadorId, voluntarioId, itens));
        }, Perfil.DOADOR, Perfil.VOLUNTARIO_TRIAGEM);

        r.get("/doacoes/minhas", req -> c.lista(s.doacao.listarPorDoador(req.usuario().getId()), c::doacao),
                Perfil.DOADOR);

        r.get("/doacoes/em-aberto", req -> c.lista(s.doacao.listarEmAberto(), c::doacao),
                Perfil.VOLUNTARIO_TRIAGEM, Perfil.COORDENADOR);

        r.get("/doacoes/{protocolo}", req -> {
            Doacao d = s.base.buscarDoacao(req.param("protocolo"))
                    .orElseThrow(() -> new ErroApi(404, "Protocolo não encontrado: " + req.param("protocolo")));
            if (req.usuario().getPerfil() == Perfil.DOADOR && !d.getDoadorId().equals(req.usuario().getId())) {
                throw new ErroApi(403, "Esta doação é de outro doador.");
            }
            return c.doacao(d);
        }, Perfil.DOADOR, Perfil.VOLUNTARIO_TRIAGEM, Perfil.COORDENADOR);

        r.criar("/itens/{id}/triagem", req -> {
            Triagem t = s.triagem.registrarTriagem(req.paramLong("id"), req.usuario().getId(), req.texto("resultadoTeste"),
                    enumeracao(EstadoConservacao.class, req.texto("estadoConservacao")),
                    enumeracao(Parecer.class, req.texto("parecer")));
            return Map.of("triagemId", t.getId(), "item", c.itemDoacao(s.base.itemDoacao(t.getItemId())));
        }, Perfil.VOLUNTARIO_TRIAGEM);

        r.post("/itens/{id}/nao-recebido", req -> {
            s.triagem.registrarNaoRecebido(req.paramLong("id"));
            return c.itemDoacao(s.base.itemDoacao(req.paramLong("id")));
        }, Perfil.VOLUNTARIO_TRIAGEM);

        r.criar("/itens/{id}/descarte", req -> {
            Descarte d = s.triagem.registrarDescarte(req.paramLong("id"), req.usuario().getId(),
                    req.texto("motivo"), req.texto("destinacao"));
            return Map.of("descarteId", d.getId(), "item", c.itemDoacao(s.base.itemDoacao(d.getItemId())));
        }, Perfil.VOLUNTARIO_TRIAGEM);

        r.post("/itens/{id}/reversao", req -> {
            s.triagem.reverterParecer(req.paramLong("id"));
            return c.itemDoacao(s.base.itemDoacao(req.paramLong("id")));
        }, Perfil.VOLUNTARIO_TRIAGEM);

        r.criar("/itens/{id}/catalogacao", req -> {
            DadosCatalogacao dados = new DadosCatalogacao(req.texto("tipo"), req.textoOpcional("funcionalidade"),
                    req.longo("categoriaId"), req.textoOpcional("marca"), req.textoOpcional("classificacaoUso"));
            return c.lista(s.catalogo.catalogar(req.paramLong("id"), req.usuario().getId(), dados), c::equipamento);
        }, Perfil.VOLUNTARIO_TRIAGEM);
    }

    private static DadosItemDoacao item(Map<String, Object> m) {
        Object tipo = m.get("tipo");
        Object qtd = m.get("quantidade");
        if (tipo == null || !(qtd instanceof Number n)) throw new ErroApi(400, "Cada item precisa de tipo e quantidade.");
        return new DadosItemDoacao(tipo.toString(), texto(m.get("marca")), texto(m.get("descricao")), n.intValue());
    }

    private static String texto(Object o) {
        return o == null || o.toString().isBlank() ? null : o.toString();
    }

    static <E extends Enum<E>> E enumeracao(Class<E> tipo, String valor) {
        try {
            return Enum.valueOf(tipo, valor.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ErroApi(400, "Valor inválido para " + tipo.getSimpleName() + ": " + valor);
        }
    }
}
