package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.Solicitacao;
import br.infnet.doacoes.model.StatusSolicitacao;

import java.nio.file.Path;
import java.util.List;

/** MR01: categoria e quantidades saíram deste arquivo e foram para itens_solicitacao.csv. */
public class SolicitacaoCsv extends CsvRepository<Solicitacao> {
    public SolicitacaoCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"numero", "solicitanteId", "coordenadorId", "dataSolicitacao", "justificativa",
                "status", "dataDecisao", "motivoDecisao"};
    }

    @Override
    protected Object[] paraCampos(Solicitacao s) {
        return new Object[]{s.getNumero(), s.getSolicitanteId(), s.getCoordenadorId(), s.getDataSolicitacao(),
                s.getJustificativa(), s.getStatus(), s.getDataDecisao(), s.getMotivoDecisao()};
    }

    @Override
    protected Solicitacao deCampos(List<String> f) {
        return new Solicitacao(f.get(0), Long.parseLong(f.get(1)), Conv.longo(f.get(2)), Conv.dataHora(f.get(3)),
                f.get(4), StatusSolicitacao.valueOf(f.get(5)), Conv.dataHora(f.get(6)),
                CsvUtil.vazioComoNulo(f.get(7)));
    }
}
