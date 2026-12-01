package br.infnet.doacoes.model;

import java.time.LocalDate;
import java.util.List;

/** Registro da entrega efetiva dos equipamentos (UC09). */
public class Entrega {
    private final Long id;
    private final String solicitacaoNumero;
    private final Long coordenadorId;
    private final LocalDate dataEntrega;
    private final String nomeRecebedor;
    private final List<String> codigosEquipamentos;

    public Entrega(Long id, String solicitacaoNumero, Long coordenadorId, LocalDate dataEntrega,
                   String nomeRecebedor, List<String> codigosEquipamentos) {
        if (codigosEquipamentos == null || codigosEquipamentos.isEmpty()) {
            throw new RegraNegocioException("A entrega precisa de ao menos um equipamento.");
        }
        if (nomeRecebedor == null || nomeRecebedor.isBlank()) {
            throw new RegraNegocioException("Informe quem recebeu os equipamentos.");
        }
        this.id = id;
        this.solicitacaoNumero = solicitacaoNumero;
        this.coordenadorId = coordenadorId;
        this.dataEntrega = dataEntrega;
        this.nomeRecebedor = nomeRecebedor;
        this.codigosEquipamentos = List.copyOf(codigosEquipamentos);
    }

    public Long getId() { return id; }
    public String getSolicitacaoNumero() { return solicitacaoNumero; }
    public Long getCoordenadorId() { return coordenadorId; }
    public LocalDate getDataEntrega() { return dataEntrega; }
    public String getNomeRecebedor() { return nomeRecebedor; }
    public List<String> getCodigosEquipamentos() { return codigosEquipamentos; }
}
