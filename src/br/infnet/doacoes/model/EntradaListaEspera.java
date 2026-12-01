package br.infnet.doacoes.model;

import java.time.LocalDateTime;

/** MR02: inscrição de um solicitante na fila de uma categoria sem estoque (UC16). */
public class EntradaListaEspera {
    private final Long id;
    private final Long solicitanteId;
    private final Long categoriaId;
    private final int quantidade;
    private final LocalDateTime dataEntrada;
    private StatusListaEspera status;
    private LocalDateTime dataNotificacao;

    public EntradaListaEspera(Long id, Long solicitanteId, Long categoriaId, int quantidade,
                              LocalDateTime dataEntrada, StatusListaEspera status, LocalDateTime dataNotificacao) {
        if (quantidade < 1) throw new RegraNegocioException("A quantidade deve ser no mínimo 1.");
        this.id = id;
        this.solicitanteId = solicitanteId;
        this.categoriaId = categoriaId;
        this.quantidade = quantidade;
        this.dataEntrada = dataEntrada;
        this.status = status;
        this.dataNotificacao = dataNotificacao;
    }

    /** UC16 - passo 4: chegou equipamento da categoria; o solicitante é avisado. */
    public void notificar() {
        if (status != StatusListaEspera.AGUARDANDO) throw new RegraNegocioException("Inscrição " + id + " não está aguardando.");
        this.status = StatusListaEspera.NOTIFICADA;
        this.dataNotificacao = LocalDateTime.now().withNano(0);
    }

    /** UC16 - passo 6: o solicitante abriu a solicitação (UC06) para a categoria. */
    public void atender() {
        if (status == StatusListaEspera.CANCELADA) throw new RegraNegocioException("Inscrição " + id + " cancelada.");
        this.status = StatusListaEspera.ATENDIDA;
    }

    /** UC16 - A2. */
    public void cancelar() {
        if (status == StatusListaEspera.ATENDIDA) throw new RegraNegocioException("Inscrição " + id + " já atendida.");
        this.status = StatusListaEspera.CANCELADA;
    }

    public boolean isAtiva() { return status == StatusListaEspera.AGUARDANDO || status == StatusListaEspera.NOTIFICADA; }
    public Long getId() { return id; }
    public Long getSolicitanteId() { return solicitanteId; }
    public Long getCategoriaId() { return categoriaId; }
    public int getQuantidade() { return quantidade; }
    public LocalDateTime getDataEntrada() { return dataEntrada; }
    public StatusListaEspera getStatus() { return status; }
    public LocalDateTime getDataNotificacao() { return dataNotificacao; }

    @Override
    public String toString() {
        return String.format("espera %d: solicitante=%d cat=%d qtd=%d %s", id, solicitanteId, categoriaId, quantidade, status);
    }
}
