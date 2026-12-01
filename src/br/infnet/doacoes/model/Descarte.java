package br.infnet.doacoes.model;

import java.time.LocalDateTime;

/** Saída definitiva de um item reprovado (UC03 / RN01). */
public class Descarte {
    private final Long id;
    private final Long itemId;
    private final Long triagemId;
    private final Long voluntarioId;
    private final LocalDateTime dataDescarte;
    private final String motivo;
    private final String destinacao;

    public Descarte(Long id, Long itemId, Long triagemId, Long voluntarioId, LocalDateTime dataDescarte,
                    String motivo, String destinacao) {
        if (motivo == null || motivo.isBlank()) throw new RegraNegocioException("O motivo do descarte é obrigatório.");
        if (destinacao == null || destinacao.isBlank()) throw new RegraNegocioException("A destinação é obrigatória.");
        this.id = id;
        this.itemId = itemId;
        this.triagemId = triagemId;
        this.voluntarioId = voluntarioId;
        this.dataDescarte = dataDescarte;
        this.motivo = motivo;
        this.destinacao = destinacao;
    }

    public Long getId() { return id; }
    public Long getItemId() { return itemId; }
    public Long getTriagemId() { return triagemId; }
    public Long getVoluntarioId() { return voluntarioId; }
    public LocalDateTime getDataDescarte() { return dataDescarte; }
    public String getMotivo() { return motivo; }
    public String getDestinacao() { return destinacao; }
}
