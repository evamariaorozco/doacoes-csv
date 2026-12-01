package br.infnet.doacoes.model;

/** MR01: cada categoria pedida dentro de uma solicitação, com quantidade própria. */
public class ItemSolicitacao {
    private final Long id;
    private String solicitacaoNumero;
    private final Long categoriaId;
    private final int quantidadeSolicitada;
    private int quantidadeAprovada;

    public ItemSolicitacao(Long id, String solicitacaoNumero, Long categoriaId,
                           int quantidadeSolicitada, int quantidadeAprovada) {
        if (quantidadeSolicitada < 1) throw new RegraNegocioException("A quantidade solicitada deve ser no mínimo 1.");
        this.id = id;
        this.solicitacaoNumero = solicitacaoNumero;
        this.categoriaId = categoriaId;
        this.quantidadeSolicitada = quantidadeSolicitada;
        this.quantidadeAprovada = quantidadeAprovada;
    }

    /** UC08: aprovação por item; zero significa item recusado. */
    public void aprovar(int quantidade) {
        if (quantidade < 0 || quantidade > quantidadeSolicitada) {
            throw new RegraNegocioException(String.format(
                    "Quantidade aprovada (%d) deve estar entre 0 e %d.", quantidade, quantidadeSolicitada));
        }
        this.quantidadeAprovada = quantidade;
    }

    void vincular(String numero) { this.solicitacaoNumero = numero; }

    public Long getId() { return id; }
    public String getSolicitacaoNumero() { return solicitacaoNumero; }
    public Long getCategoriaId() { return categoriaId; }
    public int getQuantidadeSolicitada() { return quantidadeSolicitada; }
    public int getQuantidadeAprovada() { return quantidadeAprovada; }

    @Override
    public String toString() {
        return String.format("cat=%d pedida=%d aprovada=%d", categoriaId, quantidadeSolicitada, quantidadeAprovada);
    }
}
