package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.externo.ServicoNotificacao;
import br.infnet.doacoes.model.*;

/** UC07 - Notificar Solicitação Pendente, e os demais avisos do sistema. */
public class NotificacaoService {
    private final BaseDados base;
    private final ServicoNotificacao servico;

    public NotificacaoService(BaseDados base, ServicoNotificacao servico) {
        this.base = base;
        this.servico = servico;
    }

    /** UC07: avisa todos os coordenadores ativos. A2: falha no envio não interrompe o fluxo. */
    public void notificarSolicitacaoPendente(Solicitacao s) {
        Usuario solicitante = base.buscarUsuario(s.getSolicitanteId()).orElseThrow();
        String msg = String.format("Nova solicitação %s de %s: %d equipamento(s) em %d categoria(s).",
                s.getNumero(), solicitante.getNome(), s.getQuantidadeTotalSolicitada(), s.getItens().size());
        for (Coordenador c : base.coordenadoresAtivos()) notificar(c, s.getNumero(), msg);
    }

    public Notificacao notificar(Usuario destinatario, String referencia, String mensagem) {
        Notificacao n = new Notificacao(base.proximoId(base.notificacoes, Notificacao::getId), destinatario.getId(),
                referencia, null, mensagem, StatusNotificacao.PENDENTE_REENVIO, 0);
        base.notificacoes.add(n);
        tentarEnviar(n, destinatario);
        return n;
    }

    /** Avisos recebidos por um usuário, do mais recente para o mais antigo. */
    public java.util.List<Notificacao> listarDoUsuario(Long usuarioId) {
        return base.notificacoes.stream().filter(n -> n.getDestinatarioId().equals(usuarioId))
                .sorted(java.util.Comparator.comparing(Notificacao::getId).reversed()).toList();
    }

    /** UC07 - A1: reprocessa as notificações que falharam. */
    public int reenviarPendentes() {
        int enviadas = 0;
        for (Notificacao n : base.notificacoes) {
            if (!n.isPendente()) continue;
            tentarEnviar(n, base.buscarUsuario(n.getDestinatarioId()).orElseThrow());
            if (n.getStatus() == StatusNotificacao.ENVIADA) enviadas++;
        }
        return enviadas;
    }

    private void tentarEnviar(Notificacao n, Usuario destinatario) {
        boolean ok;
        try {
            ok = servico.enviar(destinatario.getEmail(), n.getMensagem());
        } catch (RuntimeException e) {
            ok = false;
        }
        n.registrarTentativa(ok);
    }
}
