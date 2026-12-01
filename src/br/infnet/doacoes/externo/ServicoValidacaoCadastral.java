package br.infnet.doacoes.externo;

import br.infnet.doacoes.model.ResultadoValidacao;
import br.infnet.doacoes.model.TipoPessoa;

/** MR03 - ator de apoio: consulta CPF/CNPJ em bases públicas no cadastro do solicitante (UC11). */
public interface ServicoValidacaoCadastral {
    ResultadoValidacao validar(String documento, TipoPessoa tipo) throws ServicoIndisponivelException;
}
