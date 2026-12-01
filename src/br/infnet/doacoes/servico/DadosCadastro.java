package br.infnet.doacoes.servico;

/** Dados comuns do formulário de cadastro do solicitante (UC11 - passo 3). */
public record DadosCadastro(String nome, String email, String telefone, String senha, String endereco) { }
