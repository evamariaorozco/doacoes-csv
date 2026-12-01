package br.infnet.doacoes.externo;

/** Ator de apoio: serviço externo de mensageria (e-mail ou aplicativo). */
public interface ServicoNotificacao {
    /** Retorna true quando o serviço confirma o envio (UC07 - passo 4). */
    boolean enviar(String destino, String mensagem);
}
