package br.infnet.doacoes.api;

/** Erro com código HTTP: 400 dado inválido, 401 sem login, 403 sem permissão, 404 não encontrado. */
public class ErroApi extends RuntimeException {
    private final int status;

    public ErroApi(int status, String mensagem) {
        super(mensagem);
        this.status = status;
    }

    public int getStatus() { return status; }
}
