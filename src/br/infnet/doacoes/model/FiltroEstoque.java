package br.infnet.doacoes.model;

/** Critérios da consulta ao estoque (UC05). Campo nulo significa "sem filtro". */
public record FiltroEstoque(String tipo, String funcionalidade, Long categoriaId, EstadoConservacao estado) {
    public static FiltroEstoque semFiltros() { return new FiltroEstoque(null, null, null, null); }
    public static FiltroEstoque porCategoria(Long categoriaId) { return new FiltroEstoque(null, null, categoriaId, null); }
}
