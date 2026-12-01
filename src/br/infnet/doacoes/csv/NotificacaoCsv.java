package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.Notificacao;
import br.infnet.doacoes.model.StatusNotificacao;

import java.nio.file.Path;
import java.util.List;

public class NotificacaoCsv extends CsvRepository<Notificacao> {
    public NotificacaoCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"id", "destinatarioId", "referencia", "dataEnvio", "mensagem", "status", "tentativas"};
    }

    @Override
    protected Object[] paraCampos(Notificacao n) {
        return new Object[]{n.getId(), n.getDestinatarioId(), n.getReferencia(), n.getDataEnvio(), n.getMensagem(),
                n.getStatus(), n.getTentativas()};
    }

    @Override
    protected Notificacao deCampos(List<String> f) {
        return new Notificacao(Long.parseLong(f.get(0)), Long.parseLong(f.get(1)), CsvUtil.vazioComoNulo(f.get(2)),
                Conv.dataHora(f.get(3)), f.get(4), StatusNotificacao.valueOf(f.get(5)), Integer.parseInt(f.get(6)));
    }
}
