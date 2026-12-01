package br.infnet.doacoes.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

/**
 * Pedido de equipamentos feito por um solicitante (UC06, UC08 e UC09).
 * MR01: a solicitação passou a reunir vários itens, um por categoria.
 */
public class Solicitacao {
    private String numero;
    private final Long solicitanteId;
    private Long coordenadorId;
    private LocalDateTime dataSolicitacao;
    private final String justificativa;
    private StatusSolicitacao status;
    private LocalDateTime dataDecisao;
    private String motivoDecisao;
    private final List<ItemSolicitacao> itens = new ArrayList<>();

    public Solicitacao(String numero, Long solicitanteId, Long coordenadorId, LocalDateTime dataSolicitacao,
                       String justificativa, StatusSolicitacao status, LocalDateTime dataDecisao,
                       String motivoDecisao) {
        this.numero = numero;
        this.solicitanteId = solicitanteId;
        this.coordenadorId = coordenadorId;
        this.dataSolicitacao = dataSolicitacao;
        this.justificativa = justificativa;
        this.status = status;
        this.dataDecisao = dataDecisao;
        this.motivoDecisao = motivoDecisao;
    }

    /** Cria uma solicitação em edição (UC06 - passo 1). */
    public static Solicitacao nova(Long solicitanteId, String justificativa) {
        return new Solicitacao(null, solicitanteId, null, null, justificativa, null, null, null);
    }

    /** UC06 - passo 3; RN06: uma categoria aparece uma única vez por solicitação. */
    public void adicionarItem(ItemSolicitacao item) {
        if (buscarItem(item.getCategoriaId()).isPresent()) {
            throw new RegraNegocioException("Categoria " + item.getCategoriaId() + " já incluída nesta solicitação.");
        }
        itens.add(item);
    }

    public void vincularItem(ItemSolicitacao item) { itens.add(item); }

    /** UC06 - passos 5 e 6. */
    public void enviar(String numero) {
        if (itens.isEmpty()) throw new RegraNegocioException("A solicitação precisa de ao menos um item.");
        if (justificativa == null || justificativa.isBlank()) {
            throw new RegraNegocioException("A justificativa é obrigatória.");
        }
        this.numero = numero;
        this.dataSolicitacao = LocalDateTime.now().withNano(0);
        this.status = StatusSolicitacao.PENDENTE_APROVACAO;
        itens.forEach(i -> i.vincular(numero));
    }

    /** UC08: consolida as quantidades aprovadas em cada item e define o status. */
    public void registrarDecisao(Long coordenadorId, String motivo) {
        exigirPendente();
        int aprovada = getQuantidadeTotalAprovada();
        if (aprovada == 0) {
            recusar(coordenadorId, motivo);
            return;
        }
        boolean parcial = aprovada < getQuantidadeTotalSolicitada();
        if (parcial && (motivo == null || motivo.isBlank())) {
            throw new RegraNegocioException("Aprovação parcial exige a justificativa do ajuste (UC08 - A2).");
        }
        this.status = parcial ? StatusSolicitacao.APROVADA_PARCIAL : StatusSolicitacao.APROVADA;
        decidir(coordenadorId, motivo);
    }

    /** UC08 - A1: recusa com motivo obrigatório. */
    public void recusar(Long coordenadorId, String motivo) {
        exigirPendente();
        if (motivo == null || motivo.isBlank()) throw new RegraNegocioException("O motivo da recusa é obrigatório.");
        itens.forEach(i -> i.aprovar(0));
        this.status = StatusSolicitacao.RECUSADA;
        decidir(coordenadorId, motivo);
    }

    /** UC09: encerra ou mantém aberta, conforme restem equipamentos reservados. */
    public void registrarEntrega(boolean restamReservados) {
        if (!isAprovada()) throw new RegraNegocioException("Solicitação " + numero + " não está aprovada.");
        this.status = restamReservados ? StatusSolicitacao.PARCIALMENTE_ENTREGUE : StatusSolicitacao.ENCERRADA;
    }

    /** UC09 - A2: não comparecimento. Se algo já foi entregue, encerra; senão, cancela. */
    public void cancelarSaldo(boolean houveEntrega, String motivo) {
        if (!isAprovada()) throw new RegraNegocioException("Solicitação " + numero + " não está aprovada.");
        this.status = houveEntrega ? StatusSolicitacao.ENCERRADA : StatusSolicitacao.CANCELADA;
        this.motivoDecisao = motivo;
    }

    /** UC06 - A3: pedido ainda não concluído. */
    public boolean isEmAberto() {
        return status == StatusSolicitacao.PENDENTE_APROVACAO || isAprovada();
    }

    public boolean isAprovada() {
        return status == StatusSolicitacao.APROVADA || status == StatusSolicitacao.APROVADA_PARCIAL
                || status == StatusSolicitacao.PARCIALMENTE_ENTREGUE;
    }

    public Optional<ItemSolicitacao> buscarItem(Long categoriaId) {
        return itens.stream().filter(i -> i.getCategoriaId().equals(categoriaId)).findFirst();
    }

    public int getQuantidadeTotalSolicitada() {
        return itens.stream().mapToInt(ItemSolicitacao::getQuantidadeSolicitada).sum();
    }

    public int getQuantidadeTotalAprovada() {
        return itens.stream().mapToInt(ItemSolicitacao::getQuantidadeAprovada).sum();
    }

    private void exigirPendente() {
        if (status != StatusSolicitacao.PENDENTE_APROVACAO) {
            throw new RegraNegocioException("Solicitação " + numero + " não está pendente.");
        }
    }

    private void decidir(Long coordenadorId, String motivo) {
        this.coordenadorId = coordenadorId;
        this.motivoDecisao = motivo;
        this.dataDecisao = LocalDateTime.now().withNano(0);
    }

    public String getNumero() { return numero; }
    public Long getSolicitanteId() { return solicitanteId; }
    public Long getCoordenadorId() { return coordenadorId; }
    public LocalDateTime getDataSolicitacao() { return dataSolicitacao; }
    public String getJustificativa() { return justificativa; }
    public StatusSolicitacao getStatus() { return status; }
    public LocalDateTime getDataDecisao() { return dataDecisao; }
    public String getMotivoDecisao() { return motivoDecisao; }
    public List<ItemSolicitacao> getItens() { return Collections.unmodifiableList(itens); }

    @Override
    public String toString() {
        return String.format("%s solicitante=%d itens=%s status=%s", numero, solicitanteId, itens, status);
    }
}
