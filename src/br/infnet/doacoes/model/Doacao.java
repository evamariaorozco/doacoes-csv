package br.infnet.doacoes.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Registro da entrada de uma doação (UC01). Compõe os itens declarados (A03). */
public class Doacao {
    private String protocolo;
    private final Long doadorId;
    private final Long voluntarioId; // preenchido só na doação presencial (UC01 - A2)
    private LocalDateTime dataRegistro;
    private StatusDoacao status;
    private final List<ItemDoacao> itens = new ArrayList<>();

    public Doacao(String protocolo, Long doadorId, Long voluntarioId, LocalDateTime dataRegistro, StatusDoacao status) {
        this.protocolo = protocolo;
        this.doadorId = doadorId;
        this.voluntarioId = voluntarioId;
        this.dataRegistro = dataRegistro;
        this.status = status;
    }

    /** Cria uma doação em edição, ainda sem protocolo. */
    public static Doacao nova(Long doadorId, Long voluntarioId) {
        return new Doacao(null, doadorId, voluntarioId, null, null);
    }

    /** UC01 - passo 5. */
    public void adicionarItem(ItemDoacao item) {
        if (protocolo != null) throw new RegraNegocioException("Doação " + protocolo + " já confirmada.");
        itens.add(item);
    }

    /** Usado na carga dos arquivos para religar os itens já gravados. */
    public void vincularItem(ItemDoacao item) { itens.add(item); }

    /** UC01 - passos 6 a 8; A3: não há doação sem itens. */
    public void confirmar(String protocolo) {
        if (itens.isEmpty()) throw new RegraNegocioException("Informe ao menos um equipamento (UC01 - A3).");
        this.protocolo = protocolo;
        this.dataRegistro = LocalDateTime.now().withNano(0);
        this.status = StatusDoacao.REGISTRADA;
        itens.forEach(i -> i.aguardarTriagem(protocolo));
    }

    /** UC02 - passo 8: a doação fica TRIADA quando todos os itens têm destino. */
    public void atualizarStatus() {
        if (itens.stream().allMatch(ItemDoacao::isFinalizado)) {
            status = StatusDoacao.TRIADA;
        } else if (itens.stream().anyMatch(i -> i.getStatus() != StatusItemDoacao.AGUARDANDO_TRIAGEM)) {
            status = StatusDoacao.EM_TRIAGEM;
        }
    }

    public List<ItemDoacao> itensPendentesDeTriagem() {
        return itens.stream().filter(i -> i.getStatus() == StatusItemDoacao.AGUARDANDO_TRIAGEM).toList();
    }

    public boolean isPresencial() { return voluntarioId != null; }
    public String getProtocolo() { return protocolo; }
    public Long getDoadorId() { return doadorId; }
    public Long getVoluntarioId() { return voluntarioId; }
    public LocalDateTime getDataRegistro() { return dataRegistro; }
    public StatusDoacao getStatus() { return status; }
    public List<ItemDoacao> getItens() { return Collections.unmodifiableList(itens); }

    @Override
    public String toString() {
        return String.format("%s doador=%d itens=%d %s%s", protocolo, doadorId, itens.size(), status,
                isPresencial() ? " (presencial)" : "");
    }
}
