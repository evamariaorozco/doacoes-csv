package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.*;

import java.util.List;

/** UC01 - Registrar Doação. */
public class DoacaoService {
    private final BaseDados base;

    public DoacaoService(BaseDados base) { this.base = base; }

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
