package br.infnet.doacoes.api;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.*;
import br.infnet.doacoes.servico.Relatorio;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Transforma os objetos do modelo em mapas, que o Roteador escreve como JSON. */
public class Conversor {
    private final BaseDados base;

    public Conversor(BaseDados base) {
        this.base = base;
    }

    private String nomeUsuario(Long id) {
        return id == null ? null : base.buscarUsuario(id).map(Usuario::getNome).orElse("?");
    }

    private String nomeCategoria(Long id) {
        return base.categorias.stream().filter(c -> c.getId().equals(id)).map(Categoria::getNome).findFirst().orElse("?");
    }

    public Map<String, Object> usuario(Usuario u) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", u.getId());
        m.put("nome", u.getNome());
        m.put("email", u.getEmail());
        m.put("perfil", u.getPerfil());
        if (u instanceof Solicitante s) {
            m.put("situacaoCadastro", s.getSituacaoCadastro());
            m.put("motivoRejeicao", s.getMotivoRejeicao());
        }
        return m;
    }

    public Map<String, Object> categoria(Categoria c) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", c.getId());
        m.put("nome", c.getNome());
        m.put("descricao", c.getDescricao());
        m.put("disponiveis", base.contarDisponiveis(c.getId()));
        return m;
    }

    public Map<String, Object> equipamento(Equipamento e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("codigo", e.getCodigo());
        m.put("tipo", e.getTipo());
        m.put("marca", e.getMarca());
        m.put("funcionalidade", e.getFuncionalidade());
        m.put("categoriaId", e.getCategoriaId());
        m.put("categoria", nomeCategoria(e.getCategoriaId()));
        m.put("estadoConservacao", e.getEstadoConservacao());
        m.put("classificacaoUso", e.getClassificacaoUso());
        m.put("status", e.getStatus());
        return m;
    }

    public Map<String, Object> doacao(Doacao d) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("protocolo", d.getProtocolo());
        m.put("doador", nomeUsuario(d.getDoadorId()));
        m.put("dataRegistro", d.getDataRegistro());
        m.put("presencial", d.isPresencial());
        m.put("status", d.getStatus());
        m.put("itens", d.getItens().stream().map(this::itemDoacao).toList());
        return m;
    }

    public Map<String, Object> itemDoacao(ItemDoacao i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", i.getId());
        m.put("tipo", i.getTipo());
        m.put("marca", i.getMarca());
        m.put("descricao", i.getDescricao());
        m.put("quantidade", i.getQuantidade());
        m.put("status", i.getStatus());
        return m;
    }

    public Map<String, Object> solicitacao(Solicitacao s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("numero", s.getNumero());
        m.put("solicitanteId", s.getSolicitanteId());
        m.put("solicitante", nomeUsuario(s.getSolicitanteId()));
        m.put("dataSolicitacao", s.getDataSolicitacao());
        m.put("justificativa", s.getJustificativa());
        m.put("status", s.getStatus());
        m.put("motivoDecisao", s.getMotivoDecisao());
        m.put("totalSolicitado", s.getQuantidadeTotalSolicitada());
        m.put("totalAprovado", s.getQuantidadeTotalAprovada());
        m.put("itens", s.getItens().stream().map(this::itemSolicitacao).toList());
        return m;
    }

    public Map<String, Object> itemSolicitacao(ItemSolicitacao i) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("categoriaId", i.getCategoriaId());
        m.put("categoria", nomeCategoria(i.getCategoriaId()));
        m.put("quantidadeSolicitada", i.getQuantidadeSolicitada());
        m.put("quantidadeAprovada", i.getQuantidadeAprovada());
        m.put("disponiveis", base.contarDisponiveis(i.getCategoriaId()));
        return m;
    }

    public Map<String, Object> entrega(Entrega e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", e.getId());
        m.put("solicitacao", e.getSolicitacaoNumero());
        m.put("dataEntrega", e.getDataEntrega());
        m.put("nomeRecebedor", e.getNomeRecebedor());
        m.put("equipamentos", e.getCodigosEquipamentos());
        return m;
    }

    public Map<String, Object> notificacao(Notificacao n) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", n.getId());
        m.put("dataEnvio", n.getDataEnvio());
        m.put("mensagem", n.getMensagem());
        m.put("status", n.getStatus());
        return m;
    }

    public Map<String, Object> espera(EntradaListaEspera e) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", e.getId());
        m.put("solicitante", nomeUsuario(e.getSolicitanteId()));
        m.put("categoriaId", e.getCategoriaId());
        m.put("categoria", nomeCategoria(e.getCategoriaId()));
        m.put("quantidade", e.getQuantidade());
        m.put("dataEntrada", e.getDataEntrada());
        m.put("status", e.getStatus());
        return m;
    }

    public Map<String, Object> relatorio(Relatorio r) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("inicio", r.inicio());
        m.put("fim", r.fim());
        m.put("doacoesRecebidas", r.doacoesRecebidas());
        m.put("itensRecebidos", r.itensRecebidos());
        m.put("itensDescartados", r.itensDescartados());
        m.put("equipamentosCatalogados", r.equipamentosCatalogados());
        m.put("equipamentosEntregues", r.equipamentosEntregues());
        m.put("entregasPorSolicitante", r.entregasPorSolicitante());
        m.put("vazio", r.vazio());
        return m;
    }

    public <T> List<Map<String, Object>> lista(List<T> itens, java.util.function.Function<T, Map<String, Object>> f) {
        return itens.stream().map(f).toList();
    }
}
