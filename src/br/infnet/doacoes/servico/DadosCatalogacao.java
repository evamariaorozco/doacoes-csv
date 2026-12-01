package br.infnet.doacoes.servico;

/** Campos do formulário de catalogação (UC04 - passo 2). O estado vem da triagem. */
public record DadosCatalogacao(String tipo, String funcionalidade, Long categoriaId, String marca,
                               String classificacaoUso) { }
