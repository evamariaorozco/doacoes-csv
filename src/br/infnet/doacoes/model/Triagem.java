package br.infnet.doacoes.model;

import java.time.LocalDateTime;

/** Avaliação técnica de um item recebido (UC02). */
public class Triagem {
    private final Long id;
    private final Long itemId;
    private final Long voluntarioId;
    private final LocalDateTime dataAvaliacao;
    private final String resultadoTeste;
    private final EstadoConservacao estadoConservacao;
    private final Parecer parecer;

    public Triagem(Long id, Long itemId, Long voluntarioId, LocalDateTime dataAvaliacao, String resultadoTeste,
                   EstadoConservacao estadoConservacao, Parecer parecer) {
        if (resultadoTeste == null || resultadoTeste.isBlank()) {
            throw new RegraNegocioException("O resultado do teste é obrigatório.");
        }
        // RN04: equipamento inservível não pode ser aprovado.
        if (estadoConservacao == EstadoConservacao.INSERVIVEL && parecer == Parecer.APROVADO) {
            throw new RegraNegocioException("Item inservível não pode receber parecer aprovado (RN04).");
        }
        this.id = id;
        this.itemId = itemId;
        this.voluntarioId = voluntarioId;
        this.dataAvaliacao = dataAvaliacao;
        this.resultadoTeste = resultadoTeste;
        this.estadoConservacao = estadoConservacao;
        this.parecer = parecer;
    }

    public boolean isAprovado() { return parecer == Parecer.APROVADO; }
    public Long getId() { return id; }
    public Long getItemId() { return itemId; }
    public Long getVoluntarioId() { return voluntarioId; }
    public LocalDateTime getDataAvaliacao() { return dataAvaliacao; }
    public String getResultadoTeste() { return resultadoTeste; }
    public EstadoConservacao getEstadoConservacao() { return estadoConservacao; }
    public Parecer getParecer() { return parecer; }
}
