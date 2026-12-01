package br.infnet.doacoes.servico;

/** Um equipamento informado pelo doador no formulário (UC01 - passo 5). */
public record DadosItemDoacao(String tipo, String marca, String descricao, int quantidade) { }
