package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.Entrega;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

/** Os códigos dos equipamentos entregues ficam em uma coluna, separados por "|". */
public class EntregaCsv extends CsvRepository<Entrega> {
    public EntregaCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"id", "solicitacaoNumero", "coordenadorId", "dataEntrega", "nomeRecebedor", "equipamentos"};
    }

    @Override
    protected Object[] paraCampos(Entrega e) {
        return new Object[]{e.getId(), e.getSolicitacaoNumero(), e.getCoordenadorId(), e.getDataEntrega(),
                e.getNomeRecebedor(), String.join("|", e.getCodigosEquipamentos())};
    }

    @Override
    protected Entrega deCampos(List<String> f) {
        return new Entrega(Long.parseLong(f.get(0)), f.get(1), Long.parseLong(f.get(2)), Conv.data(f.get(3)),
                f.get(4), Arrays.asList(f.get(5).split("\\|")));
    }
}
