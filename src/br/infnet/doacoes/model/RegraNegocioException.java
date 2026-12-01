package br.infnet.doacoes.model;

/** Violação de uma regra de negócio ou de uma pré-condição de caso de uso. */
public class RegraNegocioException extends RuntimeException {
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
