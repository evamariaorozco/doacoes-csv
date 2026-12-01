package br.infnet.doacoes.externo;

/** Implementação de demonstração: escreve a mensagem no console e pode simular falhas (UC07 - A1). */
public class ServicoNotificacaoConsole implements ServicoNotificacao {
    private int falhasSimuladas;

    public void simularFalhas(int quantidade) { this.falhasSimuladas = quantidade; }

    @Override
    public boolean enviar(String destino, String mensagem) {
        if (falhasSimuladas > 0) {
            falhasSimuladas--;
            System.out.printf("    [notificação] FALHA ao enviar para %s%n", destino);
            return false;
        }
        System.out.printf("    [notificação] para %s: %s%n", destino, mensagem);
        return true;
    }
}
