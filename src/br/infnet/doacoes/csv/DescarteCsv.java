package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.Descarte;

import java.nio.file.Path;
import java.util.List;

public class DescarteCsv extends CsvRepository<Descarte> {
    public DescarteCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"id", "itemId", "triagemId", "voluntarioId", "dataDescarte", "motivo", "destinacao"};
    }

    @Override
    protected Object[] paraCampos(Descarte d) {
        return new Object[]{d.getId(), d.getItemId(), d.getTriagemId(), d.getVoluntarioId(), d.getDataDescarte(),
                d.getMotivo(), d.getDestinacao()};
    }

    @Override
    protected Descarte deCampos(List<String> f) {
        return new Descarte(Long.parseLong(f.get(0)), Long.parseLong(f.get(1)), Conv.longo(f.get(2)),
                Long.parseLong(f.get(3)), Conv.dataHora(f.get(4)), f.get(5), f.get(6));
    }
}
