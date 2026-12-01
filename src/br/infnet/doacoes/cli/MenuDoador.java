package br.infnet.doacoes.cli;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Menu do doador: registrar doação (UC01) e acompanhar as doações. */
public class MenuDoador extends Menu {

    public MenuDoador(ClienteApi api, Entrada entrada, Map<String, Object> usuario) {
        super(api, entrada, usuario);
        opcao("Registrar nova doação", () -> registrarDoacao(api, entrada, null));
        opcao("Minhas doações", this::minhasDoacoes);
        opcao("Minhas notificações", this::verNotificacoes);
    }

    @Override
    protected String nomeDoPerfil() { return "Doador"; }

    /** Usado também pelo voluntário no balcão (doadorEmail preenchido). */
    static void registrarDoacao(ClienteApi api, Entrada entrada, String doadorEmail) {
        Tela.titulo("Nova doação");
        Tela.info("Informe cada equipamento. Itens iguais podem ir juntos com a quantidade.");
        List<Map<String, Object>> itens = new ArrayList<>();
        do {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("tipo", entrada.texto("Tipo (ex.: teclado, mouse, notebook)"));
            item.put("marca", entrada.textoOpcional("Marca", null));
            item.put("descricao", entrada.textoOpcional("Como ele está? (ex.: funcionando, tela riscada)", null));
            item.put("quantidade", entrada.inteiro("Quantidade", 1, 100, 1));
            itens.add(item);
        } while (entrada.simNao("Adicionar outro equipamento?"));

        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("itens", itens);
        if (doadorEmail != null) corpo.put("doadorEmail", doadorEmail);
        Map<String, Object> doacao = api.postObjeto("/doacoes", corpo);
        Tela.ok("Doação registrada! Protocolo: " + doacao.get("protocolo"));
        Tela.info("Leve os equipamentos à ONG informando este protocolo.");
    }

    private void minhasDoacoes() {
        Tela.titulo("Minhas doações");
        List<Map<String, Object>> doacoes = api.getLista("/doacoes/minhas");
        if (doacoes.isEmpty()) {
            Tela.info("Você ainda não registrou doações.");
            return;
        }
        for (Map<String, Object> d : doacoes) {
            System.out.printf("%n  %s | %s | %s%n", d.get("protocolo"), Tela.txt(d, "dataRegistro"), Tela.status(d.get("status")));
            for (Map<String, Object> i : Tela.lista(d, "itens")) {
                System.out.printf("     %dx %-15s %s%n", Tela.num(i, "quantidade"), Tela.txt(i, "tipo"), Tela.status(i.get("status")));
            }
        }
    }
}
