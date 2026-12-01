package br.infnet.doacoes.model;

import java.time.LocalDateTime;

/** Registro de cada mensagem enviada pelo Serviço de Notificação (UC07). */
public class Notificacao {
    public static final int MAX_TENTATIVAS = 3;

    private final Long id;
    private final Long destinatarioId;
    private final String referencia; // número da solicitação ou id da lista de espera
    private LocalDateTime dataEnvio;
    private final String mensagem;
    private StatusNotificacao status;
    private int tentativas;

    public Notificacao(Long id, Long destinatarioId, String referencia, LocalDateTime dataEnvio, String mensagem,
                       StatusNotificacao status, int tentativas) {
        this.id = id;
        this.destinatarioId = destinatarioId;
        this.referencia = referencia;
        this.dataEnvio = dataEnvio;
        this.mensagem = mensagem;
        this.status = status;
        this.tentativas = tentativas;
    }

    /** UC07 - passos 4 e 5; A1: falha reprograma nova tentativa até o limite. */
    public void registrarTentativa(boolean sucesso) {
        tentativas++;
        dataEnvio = LocalDateTime.now().withNano(0);
        if (sucesso) status = StatusNotificacao.ENVIADA;
        else status = tentativas >= MAX_TENTATIVAS ? StatusNotificacao.FALHA : StatusNotificacao.PENDENTE_REENVIO;
    }

    public boolean isPendente() { return status == StatusNotificacao.PENDENTE_REENVIO; }
    public Long getId() { return id; }
    public Long getDestinatarioId() { return destinatarioId; }
    public String getReferencia() { return referencia; }
    public LocalDateTime getDataEnvio() { return dataEnvio; }
    public String getMensagem() { return mensagem; }
    public StatusNotificacao getStatus() { return status; }
    public int getTentativas() { return tentativas; }
}
