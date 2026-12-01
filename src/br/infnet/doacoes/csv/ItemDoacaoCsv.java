package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.ItemDoacao;
import br.infnet.doacoes.model.StatusItemDoacao;

import java.nio.file.Path;
import java.util.List;

public class ItemDoacaoCsv extends CsvRepository<ItemDoacao> {
    public ItemDoacaoCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"id", "protocoloDoacao", "tipo", "marca", "descricao", "quantidade", "status"};
    }

    @Override
    protected Object[] paraCampos(ItemDoacao i) {
        return new Object[]{i.getId(), i.getProtocoloDoacao(), i.getTipo(), i.getMarca(), i.getDescricao(),
                i.getQuantidade(), i.getStatus()};
    }

    @Override
    protected ItemDoacao deCampos(List<String> f) {
        return new ItemDoacao(Long.parseLong(f.get(0)), f.get(1), f.get(2), CsvUtil.vazioComoNulo(f.get(3)),
                CsvUtil.vazioComoNulo(f.get(4)), Integer.parseInt(f.get(5)), StatusItemDoacao.valueOf(f.get(6)));
    }
}
