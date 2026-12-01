package br.infnet.doacoes.cli;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Menu do voluntário: doação no balcão, triagem (UC02), descarte (UC03) e catalogação (UC04). */
public class MenuVoluntario extends Menu {
    private static final List<String> ESTADOS = List.of("NOVO", "BOM", "REGULAR", "INSERVIVEL");

    public MenuVoluntario(ClienteApi api, Entrada entrada, Map<String, Object> usuario) {
        super(api, entrada, usuario);
        opcao("Triar doações recebidas", this::triar);
        opcao("Registrar doação no balcão", () ->
                MenuDoador.registrarDoacao(api, entrada, entrada.texto("E-mail do doador")));
        opcao("Consultar estoque", this::consultarEstoque);
    }

    @Override
    protected String nomeDoPerfil() { return "Voluntário de triagem"; }

    private void triar() {
        Tela.titulo("Doações aguardando triagem");
        List<Map<String, Object>> doacoes = api.getLista("/doacoes/em-aberto");
        List<String> nomes = new ArrayList<>();
        for (Map<String, Object> d : doacoes) {
            nomes.add(d.get("protocolo") + " | " + d.get("doador") + " | " + Tela.lista(d, "itens").size() + " item(ns)");
        }
        if (nomes.isEmpty()) {
            Tela.info("Nenhuma doação esperando triagem.");
            return;
        }
        int e = entrada.escolher("Qual doação?", nomes);
        if (e == 0) return;
        String protocolo = doacoes.get(e - 1).get("protocolo").toString();

        // Percorre os itens e trata cada um conforme a situação em que está.
        for (Map<String, Object> item : Tela.lista(doacoes.get(e - 1), "itens")) {
            String status = item.get("status").toString();
            if (status.equals("CATALOGADO") || status.equals("DESCARTADO") || status.equals("NAO_RECEBIDO")) continue;
            String marca = item.get("marca") == null ? "" : " " + item.get("marca");
            String desc = item.get("descricao") == null ? "" : " (" + item.get("descricao") + ")";
            System.out.printf("%n  Item %d: %dx %s%s%s%n", Tela.num(item, "id"), Tela.num(item, "quantidade"),
                    Tela.txt(item, "tipo"), marca, desc);
            try {
                switch (status) {
                    case "AGUARDANDO_TRIAGEM" -> avaliar(item);
                    case "APROVADO" -> catalogar(item);
                    case "REPROVADO" -> descartar(item);
                    default -> { }
                }
            } catch (ClienteApi.FalhaApi ex) {
                Tela.erro(ex.getMessage());
            }
            if (!entrada.simNao("Continuar para o próximo item?")) break;
        }
        Map<String, Object> atual = api.getObjeto("/doacoes/" + protocolo);
        Tela.info("Situação da doação " + protocolo + ": " + Tela.status(atual.get("status")));
    }

    private void avaliar(Map<String, Object> item) {
        long id = Tela.num(item, "id");
        if (!entrada.simNao("O item chegou na ONG?")) {
            api.post("/itens/" + id + "/nao-recebido", Map.of());
            Tela.ok("Marcado como não recebido.");
            return;
        }
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("resultadoTeste", entrada.texto("Resultado do teste de funcionamento"));
        int estado = entrada.escolher("Estado de conservação:", List.of("Novo", "Bom", "Regular", "Inservível"));
        if (estado == 0) return;
        corpo.put("estadoConservacao", ESTADOS.get(estado - 1));
        boolean aprovado = estado < 4 && entrada.simNao("Aprovar o item para o estoque?");
        if (estado == 4) Tela.info("Item inservível é reprovado automaticamente (RN04).");
        corpo.put("parecer", aprovado ? "APROVADO" : "REPROVADO");
        Map<String, Object> resp = api.postObjeto("/itens/" + id + "/triagem", corpo);
        @SuppressWarnings("unchecked")
        Map<String, Object> atualizado = (Map<String, Object>) resp.get("item");
        Tela.ok("Triagem registrada.");
        if (aprovado) catalogar(atualizado);
        else descartar(atualizado);
    }

    private void catalogar(Map<String, Object> item) {
        Tela.info("Catalogação do item aprovado:");
        Map<String, Object> cat = escolherCategoria("Categoria do equipamento:");
        if (cat == null) {
            Tela.info("Catalogação adiada; o item continua aprovado.");
            return;
        }
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("categoriaId", cat.get("id"));
        corpo.put("tipo", entrada.textoOpcional("Tipo", Tela.txt(item, "tipo")));
        corpo.put("marca", entrada.textoOpcional("Marca", item.get("marca") == null ? null : item.get("marca").toString()));
        corpo.put("funcionalidade", entrada.texto("Funcionalidade (ex.: entrada de dados, exibição)"));
        corpo.put("classificacaoUso", entrada.texto("Uso indicado (ex.: estudo, trabalho)"));
        Object resp = api.post("/itens/" + Tela.num(item, "id") + "/catalogacao", corpo);
        List<String> codigos = new ArrayList<>();
        for (Object o : (List<?>) resp) codigos.add(((Map<?, ?>) o).get("codigo").toString());
        Tela.ok("Catalogado no estoque: " + String.join(", ", codigos));
    }

    private void descartar(Map<String, Object> item) {
        Tela.info("O item foi reprovado e precisa ser descartado.");
        if (entrada.simNao("Quer rever o parecer antes de descartar?")) {
            api.post("/itens/" + Tela.num(item, "id") + "/reversao", Map.of());
            Tela.ok("O item voltou para a triagem. Escolha a doação de novo para avaliá-lo.");
            return;
        }
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("motivo", entrada.texto("Motivo do descarte"));
        corpo.put("destinacao", entrada.textoOpcional("Destinação", "Ecoponto de lixo eletrônico"));
        api.post("/itens/" + Tela.num(item, "id") + "/descarte", corpo);
        Tela.ok("Descarte registrado.");
    }
}
