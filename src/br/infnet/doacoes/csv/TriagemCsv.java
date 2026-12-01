package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.EstadoConservacao;
import br.infnet.doacoes.model.Parecer;
import br.infnet.doacoes.model.Triagem;

import java.nio.file.Path;
import java.util.List;

public class TriagemCsv extends CsvRepository<Triagem> {
    public TriagemCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"id", "itemId", "voluntarioId", "dataAvaliacao", "resultadoTeste",
                "estadoConservacao", "parecer"};
    }

    @Override
    protected Object[] paraCampos(Triagem t) {
        return new Object[]{t.getId(), t.getItemId(), t.getVoluntarioId(), t.getDataAvaliacao(),
                t.getResultadoTeste(), t.getEstadoConservacao(), t.getParecer()};
    }

    @Override
    protected Triagem deCampos(List<String> f) {
        return new Triagem(Long.parseLong(f.get(0)), Long.parseLong(f.get(1)), Long.parseLong(f.get(2)),
                Conv.dataHora(f.get(3)), f.get(4), EstadoConservacao.valueOf(f.get(5)), Parecer.valueOf(f.get(6)));
    }
}
