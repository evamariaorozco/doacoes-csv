package br.infnet.doacoes.model;

/** Equipamento declarado pelo doador dentro de uma doação. */
public class ItemDoacao {
    private final Long id;
    private String protocoloDoacao;
    private final String tipo;
    private final String marca;
    private final String descricao;
    private final int quantidade;
    private StatusItemDoacao status;

    public ItemDoacao(Long id, String protocoloDoacao, String tipo, String marca, String descricao,
                      int quantidade, StatusItemDoacao status) {
        if (tipo == null || tipo.isBlank()) throw new RegraNegocioException("O tipo do equipamento é obrigatório.");
        if (quantidade < 1) throw new RegraNegocioException("A quantidade deve ser no mínimo 1.");
        this.id = id;
        this.protocoloDoacao = protocoloDoacao;
        this.tipo = tipo;
        this.marca = marca;
        this.descricao = descricao;
        this.quantidade = quantidade;
        this.status = status;
    }

    void aguardarTriagem(String protocolo) {
        this.protocoloDoacao = protocolo;
        this.status = StatusItemDoacao.AGUARDANDO_TRIAGEM;
    }

    /** UC02 - passo 6. */
    public void registrarParecer(Parecer parecer) {
        exigir(StatusItemDoacao.AGUARDANDO_TRIAGEM);
        this.status = parecer == Parecer.APROVADO ? StatusItemDoacao.APROVADO : StatusItemDoacao.REPROVADO;
    }

    /** UC03 - A1: reversão do parecer antes da confirmação do descarte. */
    public void reverterParecer() {
        exigir(StatusItemDoacao.REPROVADO);
        this.status = StatusItemDoacao.AGUARDANDO_TRIAGEM;
    }

    /** UC02 - A3. */
    public void marcarNaoRecebido() {
        exigir(StatusItemDoacao.AGUARDANDO_TRIAGEM);
        this.status = StatusItemDoacao.NAO_RECEBIDO;
    }

    /** UC04 - RN01: só item aprovado é catalogado. */
    public void marcarCatalogado() {
        exigir(StatusItemDoacao.APROVADO);
        this.status = StatusItemDoacao.CATALOGADO;
    }

    /** UC03 - passo 4. */
    public void marcarDescartado() {
        exigir(StatusItemDoacao.REPROVADO);
        this.status = StatusItemDoacao.DESCARTADO;
    }

    public boolean isFinalizado() {
        return status == StatusItemDoacao.CATALOGADO || status == StatusItemDoacao.DESCARTADO
                || status == StatusItemDoacao.NAO_RECEBIDO;
    }

    private void exigir(StatusItemDoacao esperado) {
        if (status != esperado) {
            throw new RegraNegocioException(String.format("Item %d está %s; a operação exige %s.", id, status, esperado));
        }
    }

    public Long getId() { return id; }
    public String getProtocoloDoacao() { return protocoloDoacao; }
    public String getTipo() { return tipo; }
    public String getMarca() { return marca; }
    public String getDescricao() { return descricao; }
    public int getQuantidade() { return quantidade; }
    public StatusItemDoacao getStatus() { return status; }

    @Override
    public String toString() {
        return String.format("item %d: %dx %s %s - %s", id, quantidade, tipo, marca == null ? "" : marca, status);
    }
}
