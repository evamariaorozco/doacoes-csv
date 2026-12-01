package br.infnet.doacoes.externo;

/** O serviço externo não respondeu (UC11 - A2). */
public class ServicoIndisponivelException extends RuntimeException {
    public ServicoIndisponivelException(String mensagem) { super(mensagem); }
}
