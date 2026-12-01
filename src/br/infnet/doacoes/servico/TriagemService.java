package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.*;

import java.time.LocalDateTime;
import java.util.List;

/** UC02 - Realizar Triagem e UC03 - Registrar Descarte. */
public class TriagemService {
    private final BaseDados base;

    public TriagemService(BaseDados base) { this.base = base; }

    /** UC02 - passos 1 e 2. */
    public List<ItemDoacao> listarPendentes(String protocolo) {
        Doacao d = base.buscarDoacao(protocolo)
                .orElseThrow(() -> new RegraNegocioException("Protocolo não encontrado: " + protocolo));
        return d.itensPendentesDeTriagem();
    }

    /** UC02 - passos 3 a 6. */
    public Triagem registrarTriagem(Long itemId, Long voluntarioId, String resultadoTeste,
                                    EstadoConservacao estado, Parecer parecer) {
        base.usuario(voluntarioId, VoluntarioTriagem.class);
        ItemDoacao item = base.itemDoacao(itemId);
        Triagem t = new Triagem(base.proximoId(base.triagens, Triagem::getId), itemId, voluntarioId,
                LocalDateTime.now().withNano(0), resultadoTeste, estado, parecer);
        item.registrarParecer(parecer);
        base.triagens.add(t);
        base.doacaoDoItem(item).atualizarStatus();
        base.salvar();
        return t;
    }

    /** UC02 - A3. */
    public void registrarNaoRecebido(Long itemId) {
        ItemDoacao item = base.itemDoacao(itemId);
        item.marcarNaoRecebido();
        base.doacaoDoItem(item).atualizarStatus();
        base.salvar();
    }

    /** UC03 - passos 1 a 5; RN01. */
    public Descarte registrarDescarte(Long itemId, Long voluntarioId, String motivo, String destinacao) {
        base.usuario(voluntarioId, VoluntarioTriagem.class);
        ItemDoacao item = base.itemDoacao(itemId);
        Triagem triagem = base.triagemDoItem(itemId)
                .orElseThrow(() -> new RegraNegocioException("Item " + itemId + " ainda não foi triado."));
        Descarte d = new Descarte(base.proximoId(base.descartes, Descarte::getId), itemId, triagem.getId(),
                voluntarioId, LocalDateTime.now().withNano(0), motivo, destinacao);
        item.marcarDescartado();
        base.descartes.add(d);
        base.doacaoDoItem(item).atualizarStatus();
        base.salvar();
        return d;
    }

    /** UC03 - A1: volta o item para a triagem antes de confirmar o descarte. */
    public void reverterParecer(Long itemId) {
        ItemDoacao item = base.itemDoacao(itemId);
        item.reverterParecer();
        base.doacaoDoItem(item).atualizarStatus();
        base.salvar();
    }
}
