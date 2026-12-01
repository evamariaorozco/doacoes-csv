package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

/** MR02 - UC16 Gerenciar Lista de Espera. */
public class ListaEsperaService {
    private final BaseDados base;
    private final NotificacaoService notificacao;

    public ListaEsperaService(BaseDados base, NotificacaoService notificacao) {
        this.base = base;
        this.notificacao = notificacao;
    }

    /** UC16 - passos 1 a 3 (acionado pelo UC05 - A1 ou pelo UC06 - A1). */
    public EntradaListaEspera inscrever(Long solicitanteId, Long categoriaId, int quantidade) {
        Solicitante s = base.usuario(solicitanteId, Solicitante.class);
        if (!s.podeSolicitar()) throw new RegraNegocioException("Cadastro de " + s.getNome() + " não está validado.");
        base.categoria(categoriaId);
        boolean jaInscrito = base.listaEspera.stream().anyMatch(e -> e.isAtiva()
                && e.getSolicitanteId().equals(solicitanteId) && e.getCategoriaId().equals(categoriaId));
        if (jaInscrito) throw new RegraNegocioException("Solicitante já está na lista de espera desta categoria (RN07).");
        EntradaListaEspera e = new EntradaListaEspera(base.proximoId(base.listaEspera, EntradaListaEspera::getId),
                solicitanteId, categoriaId, quantidade, LocalDateTime.now().withNano(0),
                StatusListaEspera.AGUARDANDO, null);
        base.listaEspera.add(e);
        base.salvar();
        return e;
    }

    /**
     * UC16 - passos 4 e 5: chamado quando entra equipamento na categoria (catalogação ou liberação de reserva).
     * Percorre a fila por ordem de chegada e avisa quem pode ser atendido com o saldo disponível.
     */
    public List<EntradaListaEspera> verificarDisponibilidade(Long categoriaId) {
        long saldo = base.contarDisponiveis(categoriaId);
        List<EntradaListaEspera> fila = listarAguardando(categoriaId);
        List<EntradaListaEspera> avisadas = new java.util.ArrayList<>();
        for (EntradaListaEspera e : fila) {
            if (e.getQuantidade() > saldo) break; // respeita a ordem: ninguém fura a fila
            saldo -= e.getQuantidade();
            e.notificar();
            Usuario s = base.buscarUsuario(e.getSolicitanteId()).orElseThrow();
            notificacao.notificar(s, "ESP-" + e.getId(), String.format(
                    "Chegou equipamento da categoria %s. Abra sua solicitação para garantir a vaga.",
                    base.categoria(categoriaId).getNome()));
            avisadas.add(e);
        }
        base.salvar();
        return avisadas;
    }

    /** UC16 - passo 6: a solicitação aberta para a categoria encerra a inscrição. */
    public void registrarAtendimento(Long solicitanteId, Long categoriaId) {
        base.listaEspera.stream()
                .filter(e -> e.isAtiva() && e.getSolicitanteId().equals(solicitanteId)
                        && e.getCategoriaId().equals(categoriaId))
                .forEach(EntradaListaEspera::atender);
    }

    /** UC16 - A2: o solicitante desiste. */
    public void cancelar(Long entradaId, Long solicitanteId) {
        EntradaListaEspera e = base.listaEspera.stream().filter(x -> x.getId().equals(entradaId)).findFirst()
                .orElseThrow(() -> new RegraNegocioException("Inscrição " + entradaId + " não encontrada."));
        if (!e.getSolicitanteId().equals(solicitanteId)) throw new RegraNegocioException("Inscrição de outro solicitante.");
        e.cancelar();
        base.salvar();
    }

    /** Inscrições de um solicitante. */
    public List<EntradaListaEspera> listarDoSolicitante(Long solicitanteId) {
        return base.listaEspera.stream().filter(e -> e.getSolicitanteId().equals(solicitanteId)).toList();
    }

    /** UC16 - A1: consulta da fila pelo coordenador. */
    public List<EntradaListaEspera> listarAguardando(Long categoriaId) {
        return base.listaEspera.stream()
                .filter(e -> e.getStatus() == StatusListaEspera.AGUARDANDO && e.getCategoriaId().equals(categoriaId))
                .sorted(Comparator.comparing(EntradaListaEspera::getDataEntrada).thenComparing(EntradaListaEspera::getId))
                .toList();
    }
}
