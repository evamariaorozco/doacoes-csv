package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.*;

import java.util.List;

/** UC01 - Registrar Doação. */
public class DoacaoService {
    private final BaseDados base;

    public DoacaoService(BaseDados base) { this.base = base; }

    /** Doações de um doador, da mais recente para a mais antiga. */
    public List<Doacao> listarPorDoador(Long doadorId) {
        return base.doacoes.stream().filter(d -> d.getDoadorId().equals(doadorId))
                .sorted(java.util.Comparator.comparing(Doacao::getDataRegistro).reversed()).toList();
    }

    /** Doações que ainda têm itens sem destino (fila de trabalho do voluntário). */
    public List<Doacao> listarEmAberto() {
        return base.doacoes.stream().filter(d -> d.getStatus() != StatusDoacao.TRIADA).toList();
    }

    /**
     * @param voluntarioId preenchido quando o voluntário registra no balcão (A2); nulo quando o próprio doador registra.
     */
    public Doacao registrarDoacao(Long doadorId, Long voluntarioId, List<DadosItemDoacao> itens) {
        Doador doador = base.usuario(doadorId, Doador.class);
        if (voluntarioId != null) base.usuario(voluntarioId, VoluntarioTriagem.class);
        Doacao doacao = Doacao.nova(doador.getId(), voluntarioId);
        long proximoId = base.proximoIdItemDoacao();
        for (DadosItemDoacao d : itens) {
            doacao.adicionarItem(new ItemDoacao(proximoId++, null, d.tipo(), d.marca(), d.descricao(),
                    d.quantidade(), null));
        }
        doacao.confirmar(base.proximoCodigo("DOA", base.doacoes, Doacao::getProtocolo));
        base.doacoes.add(doacao);
        base.salvar();
        return doacao;
    }
}
