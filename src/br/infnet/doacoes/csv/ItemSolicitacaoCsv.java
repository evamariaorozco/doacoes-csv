package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.ItemSolicitacao;

import java.nio.file.Path;
import java.util.List;

public class ItemSolicitacaoCsv extends CsvRepository<ItemSolicitacao> {
    public ItemSolicitacaoCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"id", "solicitacaoNumero", "categoriaId", "quantidadeSolicitada", "quantidadeAprovada"};
    }

    @Override
    protected Object[] paraCampos(ItemSolicitacao i) {
        return new Object[]{i.getId(), i.getSolicitacaoNumero(), i.getCategoriaId(), i.getQuantidadeSolicitada(),
                i.getQuantidadeAprovada()};
    }

    @Override
    protected ItemSolicitacao deCampos(List<String> f) {
        return new ItemSolicitacao(Long.parseLong(f.get(0)), f.get(1), Long.parseLong(f.get(2)),
                Integer.parseInt(f.get(3)), Integer.parseInt(f.get(4)));
    }
}
