package br.infnet.doacoes.api;

import br.infnet.doacoes.model.EstadoConservacao;
import br.infnet.doacoes.model.FiltroEstoque;
import br.infnet.doacoes.servico.Servicos;

/** Categorias e consulta ao estoque disponível (UC05). */
public final class RotasEstoque {
    private RotasEstoque() { }

    public static void registrar(Roteador r, Servicos s, Conversor c) {
        r.get("/categorias", req -> c.lista(s.base.categorias, c::categoria), Roteador.QUALQUER_LOGADO);

        r.get("/estoque", req -> {
            String estado = req.consulta("estado");
            FiltroEstoque filtro = new FiltroEstoque(req.consulta("tipo"), req.consulta("funcionalidade"),
                    req.consultaLong("categoriaId"),
                    estado == null ? null : RotasDoacao.enumeracao(EstadoConservacao.class, estado));
            return c.lista(s.catalogo.consultarEstoque(filtro), c::equipamento);
        }, Roteador.QUALQUER_LOGADO);
    }
}
