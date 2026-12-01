package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.Doacao;
import br.infnet.doacoes.model.StatusDoacao;

import java.nio.file.Path;
import java.util.List;

public class DoacaoCsv extends CsvRepository<Doacao> {
    public DoacaoCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"protocolo", "doadorId", "voluntarioId", "dataRegistro", "status"};
    }

    @Override
    protected Object[] paraCampos(Doacao d) {
        return new Object[]{d.getProtocolo(), d.getDoadorId(), d.getVoluntarioId(), d.getDataRegistro(), d.getStatus()};
    }

    @Override
    protected Doacao deCampos(List<String> f) {
        return new Doacao(f.get(0), Long.parseLong(f.get(1)), Conv.longo(f.get(2)), Conv.dataHora(f.get(3)),
                StatusDoacao.valueOf(f.get(4)));
    }
}
