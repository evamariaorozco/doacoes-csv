package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.EntradaListaEspera;
import br.infnet.doacoes.model.StatusListaEspera;

import java.nio.file.Path;
import java.util.List;

public class ListaEsperaCsv extends CsvRepository<EntradaListaEspera> {
    public ListaEsperaCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"id", "solicitanteId", "categoriaId", "quantidade", "dataEntrada", "status", "dataNotificacao"};
    }

    @Override
    protected Object[] paraCampos(EntradaListaEspera e) {
        return new Object[]{e.getId(), e.getSolicitanteId(), e.getCategoriaId(), e.getQuantidade(),
                e.getDataEntrada(), e.getStatus(), e.getDataNotificacao()};
    }

    @Override
    protected EntradaListaEspera deCampos(List<String> f) {
        return new EntradaListaEspera(Long.parseLong(f.get(0)), Long.parseLong(f.get(1)), Long.parseLong(f.get(2)),
                Integer.parseInt(f.get(3)), Conv.dataHora(f.get(4)), StatusListaEspera.valueOf(f.get(5)),
                Conv.dataHora(f.get(6)));
    }
}
