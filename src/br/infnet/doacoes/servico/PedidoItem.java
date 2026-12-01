package br.infnet.doacoes.servico;

/** Uma linha do pedido no formulário de solicitação: categoria e quantidade (MR01). */
public record PedidoItem(Long categoriaId, int quantidade) { }
