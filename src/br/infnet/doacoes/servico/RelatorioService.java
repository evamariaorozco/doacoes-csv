package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** UC10 - Consultar Histórico e Gerar Relatórios. */
public class RelatorioService {
    private final BaseDados base;

    public RelatorioService(BaseDados base) { this.base = base; }

    /** UC10 - passos 3 e 4; A1: período sem registros é tratado pela tela com Relatorio.vazio(). */
    public Relatorio gerar(LocalDate inicio, LocalDate fim) {
        List<Doacao> doacoes = base.doacoes.stream().filter(d -> dentro(d.getDataRegistro(), inicio, fim)).toList();
        long itens = doacoes.stream().flatMap(d -> d.getItens().stream()).mapToLong(ItemDoacao::getQuantidade).sum();
        long descartados = base.descartes.stream().filter(d -> dentro(d.getDataDescarte(), inicio, fim)).count();
        long catalogados = base.equipamentos.stream()
                .filter(e -> !e.getDataCatalogacao().isBefore(inicio) && !e.getDataCatalogacao().isAfter(fim)).count();
        Map<String, Long> porSolicitante = new TreeMap<>();
        long entregues = 0;
        for (Entrega e : base.entregas) {
            if (e.getDataEntrega().isBefore(inicio) || e.getDataEntrega().isAfter(fim)) continue;
            long qtd = e.getCodigosEquipamentos().size();
            entregues += qtd;
            Solicitacao s = base.solicitacao(e.getSolicitacaoNumero());
            String nome = base.buscarUsuario(s.getSolicitanteId()).map(Usuario::getNome).orElse("?");
            porSolicitante.merge(nome, qtd, Long::sum);
        }
        return new Relatorio(inicio, fim, doacoes.size(), itens, descartados, catalogados, entregues, porSolicitante);
    }

    /** UC10 - A2: ciclo completo de um equipamento, da doação à entrega. */
    public List<String> cicloDoEquipamento(String codigo) {
        Equipamento e = base.equipamento(codigo);
        List<String> etapas = new ArrayList<>();
        if (e.getItemDoacaoId() != null) {
            ItemDoacao item = base.itemDoacao(e.getItemDoacaoId());
            Doacao d = base.doacaoDoItem(item);
            etapas.add("Doação " + d.getProtocolo() + " em " + d.getDataRegistro().toLocalDate()
                    + " por " + base.buscarUsuario(d.getDoadorId()).map(Usuario::getNome).orElse("?"));
            base.triagemDoItem(item.getId()).ifPresent(t -> etapas.add("Triagem em " + t.getDataAvaliacao().toLocalDate()
                    + ": " + t.getEstadoConservacao() + ", " + t.getParecer()));
        } else {
            etapas.add("Cadastrado antes da rastreabilidade por item (dados do TP3)");
        }
        etapas.add("Catalogado em " + e.getDataCatalogacao() + " como " + e.getCodigo());
        if (e.getSolicitacaoNumero() != null) etapas.add("Reservado para " + e.getSolicitacaoNumero());
        base.entregas.stream().filter(en -> en.getCodigosEquipamentos().contains(codigo)).findFirst()
                .ifPresent(en -> etapas.add("Entregue em " + en.getDataEntrega() + " a " + en.getNomeRecebedor()));
        etapas.add("Situação atual: " + e.getStatus());
        return etapas;
    }

    private static boolean dentro(LocalDateTime data, LocalDate inicio, LocalDate fim) {
        return data != null && !data.toLocalDate().isBefore(inicio) && !data.toLocalDate().isAfter(fim);
    }
}
