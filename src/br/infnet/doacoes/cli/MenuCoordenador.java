package br.infnet.doacoes.cli;

import java.time.LocalDate;
import java.util.*;

/** Menu do coordenador: análise (UC08), entrega (UC09), lista de espera (UC16) e relatórios (UC10). */
public class MenuCoordenador extends Menu {

    public MenuCoordenador(ClienteApi api, Entrada entrada, Map<String, Object> usuario) {
        super(api, entrada, usuario);
        opcao("Analisar pedidos pendentes", this::analisar);
        opcao("Registrar entrega", this::entregar);
        opcao("Consultar estoque", this::consultarEstoque);
        opcao("Ver lista de espera de uma categoria", this::listaEspera);
        opcao("Relatório do período", this::relatorio);
        opcao("Histórico de um equipamento", this::ciclo);
        opcao("Reenviar notificações e revalidar cadastros", this::manutencao);
        opcao("Minhas notificações", this::verNotificacoes);
    }

    @Override
    protected String nomeDoPerfil() { return "Coordenação"; }

    private void analisar() {
        Tela.titulo("Pedidos pendentes");
        List<Map<String, Object>> pendentes = api.getLista("/solicitacoes/pendentes");
        if (pendentes.isEmpty()) {
            Tela.info("Nenhum pedido esperando análise.");
            return;
        }
        List<String> nomes = pendentes.stream().map(s -> s.get("numero") + " | " + s.get("solicitante") + " | "
                + s.get("totalSolicitado") + " equipamento(s)").toList();
        int e = entrada.escolher("Qual pedido analisar?", nomes);
        if (e == 0) return;
        Map<String, Object> sol = pendentes.get(e - 1);
        String numero = sol.get("numero").toString();

        System.out.println();
        Tela.info("Solicitante: " + sol.get("solicitante"));
        Tela.info("Justificativa: " + sol.get("justificativa"));
        List<List<String>> linhas = new ArrayList<>();
        for (Map<String, Object> i : Tela.lista(sol, "itens")) {
            linhas.add(List.of(Tela.txt(i, "categoria"), Tela.txt(i, "quantidadeSolicitada"), Tela.txt(i, "disponiveis")));
        }
        Tela.tabela(List.of("Categoria", "Pedido", "Disponível"), linhas);

        int decisao = entrada.escolher("Decisão:", List.of("Aprovar (total ou parcial)", "Recusar"));
        if (decisao == 0) return;
        if (decisao == 2) {
            api.post("/solicitacoes/" + numero + "/recusa", Map.of("motivo", entrada.texto("Motivo da recusa")));
            Tela.ok("Pedido recusado e solicitante avisado.");
            return;
        }
        List<Map<String, Object>> aprovadas = new ArrayList<>();
        boolean parcial = false;
        for (Map<String, Object> i : Tela.lista(sol, "itens")) {
            int pedido = (int) Tela.num(i, "quantidadeSolicitada");
            int sugestao = (int) Math.min(pedido, Tela.num(i, "disponiveis"));
            int qtd = entrada.inteiro("Aprovar quantos em " + i.get("categoria"), 0, pedido, sugestao);
            if (qtd < pedido) parcial = true;
            aprovadas.add(Map.of("categoriaId", i.get("categoriaId"), "quantidade", qtd));
        }
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("aprovadas", aprovadas);
        if (parcial) corpo.put("motivo", entrada.texto("Aprovação parcial: explique o ajuste"));
        Map<String, Object> resp = api.postObjeto("/solicitacoes/" + numero + "/analise", corpo);
        Tela.ok("Decisão registrada: " + Tela.status(resp.get("status")) + ". Os equipamentos ficaram reservados.");
    }

    private void entregar() {
        Tela.titulo("Registrar entrega");
        List<Map<String, Object>> aprovadas = api.getLista("/solicitacoes/aprovadas");
        if (aprovadas.isEmpty()) {
            Tela.info("Nenhum pedido aprovado esperando entrega.");
            return;
        }
        List<String> nomes = aprovadas.stream().map(s -> s.get("numero") + " | " + s.get("solicitante") + " | "
                + Tela.status(s.get("status"))).toList();
        int e = entrada.escolher("Qual pedido?", nomes);
        if (e == 0) return;
        String numero = aprovadas.get(e - 1).get("numero").toString();
        List<Map<String, Object>> reservados = api.getLista("/solicitacoes/" + numero + "/reservados");
        List<String> entregues = new ArrayList<>();
        for (Map<String, Object> eq : reservados) {
            if (entrada.simNao("Entregou " + eq.get("codigo") + " (" + eq.get("tipo") + " " + Tela.txt(eq, "marca") + ")?")) {
                entregues.add(eq.get("codigo").toString());
            }
        }
        if (entregues.isEmpty()) {
            if (entrada.simNao("Nada foi entregue. O solicitante não compareceu e quer cancelar o saldo?")) {
                Map<String, Object> s = api.postObjeto("/solicitacoes/" + numero + "/cancelamento-saldo",
                        Map.of("motivo", entrada.texto("Motivo")));
                Tela.ok("Reservas liberadas. Pedido " + Tela.status(s.get("status")) + ".");
            }
            return;
        }
        Map<String, Object> corpo = new HashMap<>();
        corpo.put("equipamentos", entregues);
        corpo.put("nomeRecebedor", entrada.texto("Nome de quem recebeu"));
        corpo.put("dataEntrega", entrada.data("Data da entrega", LocalDate.now()).toString());
        api.post("/solicitacoes/" + numero + "/entregas", corpo);
        Tela.ok("Entrega registrada: " + String.join(", ", entregues));
        if (entregues.size() < reservados.size()) {
            Tela.info("Os outros equipamentos continuam reservados para uma próxima entrega.");
        }
    }

    private void listaEspera() {
        Map<String, Object> cat = escolherCategoria("Qual categoria?");
        if (cat == null) return;
        Tela.titulo("Lista de espera: " + cat.get("nome"));
        List<List<String>> linhas = new ArrayList<>();
        int pos = 1;
        for (Map<String, Object> e : api.getLista("/lista-espera?categoriaId=" + Tela.num(cat, "id"))) {
            linhas.add(List.of(String.valueOf(pos++), Tela.txt(e, "solicitante"), Tela.txt(e, "quantidade"), Tela.txt(e, "dataEntrada")));
        }
        Tela.tabela(List.of("Posição", "Solicitante", "Qtd", "Desde"), linhas);
    }

    private void relatorio() {
        Tela.titulo("Relatório do período");
        LocalDate hoje = LocalDate.now();
        LocalDate inicio = entrada.data("Início", hoje.withDayOfMonth(1));
        LocalDate fim = entrada.data("Fim", hoje);
        Map<String, Object> r = api.getObjeto("/relatorios?inicio=" + inicio + "&fim=" + fim);
        if (Boolean.TRUE.equals(r.get("vazio"))) {
            Tela.info("Não há registros nesse período.");
            return;
        }
        Tela.tabela(List.of("Indicador", "Total"), List.of(
                List.of("Doações recebidas", Tela.txt(r, "doacoesRecebidas")),
                List.of("Itens recebidos", Tela.txt(r, "itensRecebidos")),
                List.of("Itens descartados", Tela.txt(r, "itensDescartados")),
                List.of("Equipamentos catalogados", Tela.txt(r, "equipamentosCatalogados")),
                List.of("Equipamentos entregues", Tela.txt(r, "equipamentosEntregues"))));
        @SuppressWarnings("unchecked")
        Map<String, Object> porSolicitante = (Map<String, Object>) r.get("entregasPorSolicitante");
        if (porSolicitante != null && !porSolicitante.isEmpty()) {
            System.out.println();
            List<List<String>> linhas = new ArrayList<>();
            porSolicitante.forEach((nome, qtd) -> linhas.add(List.of(nome, String.valueOf(qtd))));
            Tela.tabela(List.of("Quem recebeu", "Equipamentos"), linhas);
        }
    }

    private void ciclo() {
        String codigo = entrada.texto("Código do equipamento (ex.: EQ-0001)").toUpperCase();
        Map<String, Object> r = api.getObjeto("/equipamentos/" + codigo + "/ciclo");
        Tela.titulo("Histórico de " + codigo);
        for (Object etapa : (List<?>) r.get("etapas")) Tela.info("• " + etapa);
    }

    private void manutencao() {
        Map<String, Object> n = api.postObjeto("/notificacoes/reenvio", Map.of());
        Tela.ok("Notificações reenviadas: " + n.get("reenviadas"));
        Map<String, Object> c = api.postObjeto("/cadastro/revalidacao", Map.of());
        Tela.ok("Cadastros revalidados: " + c.get("revalidados"));
    }
}
