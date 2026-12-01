package br.infnet.doacoes.model;

import java.time.LocalDate;

/** Unidade catalogada no acervo (UC04). */
public class Equipamento {
    private final String codigo;
    private final String tipo;
    private final String funcionalidade;
    private final String marca;
    private final EstadoConservacao estadoConservacao;
    private final String classificacaoUso;
    private final LocalDate dataCatalogacao;
    private StatusEquipamento status;
    private final Long categoriaId;
    private final Long itemDoacaoId;   // A08: rastreia o item de origem (nulo nos dados anteriores ao TP4)
    private final Long catalogadoPorId; // A09: voluntário que catalogou (nulo nos dados anteriores ao TP4)
    private String solicitacaoNumero;  // A14: preenchido quando reservado

    public Equipamento(String codigo, String tipo, String funcionalidade, String marca,
                       EstadoConservacao estadoConservacao, String classificacaoUso,
                       LocalDate dataCatalogacao, StatusEquipamento status,
                       Long categoriaId, Long itemDoacaoId, Long catalogadoPorId, String solicitacaoNumero) {
        if (estadoConservacao == EstadoConservacao.INSERVIVEL) {
            throw new RegraNegocioException("Equipamento inservível não entra no acervo (RN01).");
        }
        this.codigo = codigo;
        this.tipo = tipo;
        this.funcionalidade = funcionalidade;
        this.marca = marca;
        this.estadoConservacao = estadoConservacao;
        this.classificacaoUso = classificacaoUso;
        this.dataCatalogacao = dataCatalogacao;
        this.status = status;
        this.categoriaId = categoriaId;
        this.itemDoacaoId = itemDoacaoId;
        this.catalogadoPorId = catalogadoPorId;
        this.solicitacaoNumero = solicitacaoNumero;
    }

    /** RN03: a aprovação apenas reserva o equipamento. */
    public void reservar(String numeroSolicitacao) {
        if (status != StatusEquipamento.DISPONIVEL) {
            throw new RegraNegocioException("Equipamento " + codigo + " não está disponível.");
        }
        this.status = StatusEquipamento.RESERVADO;
        this.solicitacaoNumero = numeroSolicitacao;
    }

    /** Devolve o equipamento reservado ao estoque (UC09 - A1 e A2). */
    public void liberar() {
        if (status != StatusEquipamento.RESERVADO) {
            throw new RegraNegocioException("Só é possível liberar equipamento reservado.");
        }
        this.status = StatusEquipamento.DISPONIVEL;
        this.solicitacaoNumero = null;
    }

    /** RN03: a baixa ocorre somente no registro da entrega. */
    public void darBaixa() {
        if (status != StatusEquipamento.RESERVADO) {
            throw new RegraNegocioException("Só é possível entregar equipamento reservado.");
        }
        this.status = StatusEquipamento.ENTREGUE;
    }

    /** RN02 + UC05: atende aos critérios e está disponível. */
    public boolean atende(FiltroEstoque filtro) {
        return isDisponivel()
                && (filtro.tipo() == null || tipo.equalsIgnoreCase(filtro.tipo()))
                && (filtro.funcionalidade() == null || funcionalidade.equalsIgnoreCase(filtro.funcionalidade()))
                && (filtro.categoriaId() == null || categoriaId.equals(filtro.categoriaId()))
                && (filtro.estado() == null || estadoConservacao == filtro.estado());
    }

    public boolean isDisponivel() { return status == StatusEquipamento.DISPONIVEL; }
    public boolean isReservadoPara(String numero) {
        return status == StatusEquipamento.RESERVADO && numero.equals(solicitacaoNumero);
    }

    public String getCodigo() { return codigo; }
    public String getTipo() { return tipo; }
    public String getFuncionalidade() { return funcionalidade; }
    public String getMarca() { return marca; }
    public EstadoConservacao getEstadoConservacao() { return estadoConservacao; }
    public String getClassificacaoUso() { return classificacaoUso; }
    public LocalDate getDataCatalogacao() { return dataCatalogacao; }
    public StatusEquipamento getStatus() { return status; }
    public Long getCategoriaId() { return categoriaId; }
    public Long getItemDoacaoId() { return itemDoacaoId; }
    public Long getCatalogadoPorId() { return catalogadoPorId; }
    public String getSolicitacaoNumero() { return solicitacaoNumero; }

    @Override
    public String toString() {
        return String.format("%-8s %-10s %-10s cat=%d %-8s %s", codigo, tipo, marca, categoriaId,
                estadoConservacao, status);
    }
}
