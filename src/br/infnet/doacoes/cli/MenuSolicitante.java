package br.infnet.doacoes.cli;

import java.util.*;

/** Menu do beneficiário e da instituição: estoque (UC05), solicitação (UC06) e lista de espera (UC16). */
public class MenuSolicitante extends Menu {

    public MenuSolicitante(ClienteApi api, Entrada entrada, Map<String, Object> usuario) {
        super(api, entrada, usuario);
        opcao("Consultar estoque", this::consultarEstoque);
        opcao("Pedir equipamentos", this::solicitar);
        opcao("Minhas solicitações", this::minhasSolicitacoes);
        opcao("Minha lista de espera", this::minhaListaEspera);
        opcao("Minhas notificações", this::verNotificacoes);
    }

    @Override
    protected String nomeDoPerfil() {
        return "INSTITUICAO_PARCEIRA".equals(usuario.get("perfil")) ? "Instituição parceira" : "Beneficiário";
    }

    @Override
    public void executar() {
        Object situacao = usuario.get("situacaoCadastro");
        if (!"VALIDADO".equals(situacao)) {
            Tela.info("Atenção: seu cadastro está " + Tela.status(situacao)
                    + (usuario.get("motivoRejeicao") != null ? " (" + usuario.get("motivoRejeicao") + ")" : "")
                    + ". Você pode consultar o estoque, mas só pode pedir depois da validação.");
        }
        super.executar();
    }

    private void solicitar() {
        Tela.titulo("Pedir equipamentos");
        Map<String, Object> eu = api.getObjeto("/me"); // situação atualizada do cadastro
        if (!"VALIDADO".equals(eu.get("situacaoCadastro"))) {
            Tela.erro("Seu cadastro está " + Tela.status(eu.get("situacaoCadastro"))
                    + ". Só é possível pedir equipamentos depois que o documento for validado (RN05).");
            return;
        }
        // 1. Monta a lista de itens (uma categoria por item, RN06)
        Map<Long, Map<String, Object>> escolhidos = new LinkedHashMap<>();
        do {
            Map<String, Object> cat = escolherCategoria("Qual categoria você precisa?");
            if (cat == null) break;
            long id = Tela.num(cat, "id");
            if (escolhidos.containsKey(id)) {
                Tela.info("Essa categoria já está no pedido.");
                continue;
            }
            int qtd = entrada.inteiro("Quantidade", 1, 50, 1);
            escolhidos.put(id, new LinkedHashMap<>(Map.of("categoriaId", id, "quantidade", qtd, "nome", cat.get("nome"))));
        } while (entrada.simNao("Adicionar outra categoria?"));
        if (escolhidos.isEmpty()) return;

        // 2. Confere o estoque antes de enviar (UC06 - A1 e A3)
        Map<String, Object> verificacao = api.postObjeto("/solicitacoes/verificacao", Map.of("itens", itens(escolhidos)));
        for (Map<String, Object> falta : Tela.lista(verificacao, "faltas")) {
            long cat = Tela.num(falta, "categoriaId");
            long disp = Tela.num(falta, "disponiveis");
            Tela.info(String.format("Em %s só há %d disponível(is) e faltam %d.", falta.get("categoria"), disp, Tela.num(falta, "falta")));
            if (entrada.simNao("Entrar na lista de espera dessa categoria?")) {
                int qtd = ((Number) escolhidos.get(cat).get("quantidade")).intValue();
                try {
                    api.post("/lista-espera", Map.of("categoriaId", cat, "quantidade", qtd));
                    Tela.ok("Você está na lista de espera. Vamos avisar quando chegar.");
                } catch (ClienteApi.FalhaApi e) {
                    Tela.erro(e.getMessage());
                }
                escolhidos.remove(cat);
            } else if (disp > 0) {
                escolhidos.get(cat).put("quantidade", (int) disp);
                Tela.info("Quantidade ajustada para " + disp + ".");
            } else {
                escolhidos.remove(cat);
            }
        }
        if (escolhidos.isEmpty()) {
            Tela.info("Nenhum item sobrou para pedir agora.");
            return;
        }
        if (Boolean.TRUE.equals(verificacao.get("possuiSolicitacaoEmAberto"))
                && !entrada.simNao("Você já tem um pedido em andamento. Fazer outro mesmo assim?")) {
            return;
        }

        // 3. Envia
        String justificativa = entrada.texto("Por que você precisa desses equipamentos?");
        Map<String, Object> sol = api.postObjeto("/solicitacoes",
                Map.of("justificativa", justificativa, "itens", itens(escolhidos)));
        Tela.ok("Pedido enviado! Número de acompanhamento: " + sol.get("numero"));
        Tela.info("A coordenação vai analisar e você será avisado nas notificações.");
    }

    private static List<Map<String, Object>> itens(Map<Long, Map<String, Object>> escolhidos) {
        List<Map<String, Object>> lista = new ArrayList<>();
        for (Map<String, Object> e : escolhidos.values()) {
            lista.add(Map.of("categoriaId", e.get("categoriaId"), "quantidade", e.get("quantidade")));
        }
        return lista;
    }

    private void minhasSolicitacoes() {
        Tela.titulo("Minhas solicitações");
        List<Map<String, Object>> sols = api.getLista("/solicitacoes/minhas");
        if (sols.isEmpty()) {
            Tela.info("Você ainda não fez pedidos.");
            return;
        }
        for (Map<String, Object> s : sols) {
            System.out.printf("%n  %s | %s | %s%n", s.get("numero"), Tela.txt(s, "dataSolicitacao"), Tela.status(s.get("status")));
            for (Map<String, Object> i : Tela.lista(s, "itens")) {
                System.out.printf("     %-14s pedido: %d  aprovado: %d%n", Tela.txt(i, "categoria"),
                        Tela.num(i, "quantidadeSolicitada"), Tela.num(i, "quantidadeAprovada"));
            }
            if (s.get("motivoDecisao") != null) System.out.println("     Observação: " + s.get("motivoDecisao"));
        }
    }

    private void minhaListaEspera() {
        Tela.titulo("Minha lista de espera");
        List<Map<String, Object>> lista = api.getLista("/lista-espera/minhas");
        List<List<String>> linhas = new ArrayList<>();
        for (Map<String, Object> e : lista) {
            linhas.add(List.of(Tela.txt(e, "id"), Tela.txt(e, "categoria"), Tela.txt(e, "quantidade"),
                    Tela.txt(e, "dataEntrada"), Tela.status(e.get("status"))));
        }
        Tela.tabela(List.of("Nº", "Categoria", "Qtd", "Desde", "Situação"), linhas);
        List<Map<String, Object>> ativas = lista.stream()
                .filter(e -> List.of("AGUARDANDO", "NOTIFICADA").contains(e.get("status"))).toList();
        if (!ativas.isEmpty() && entrada.simNao("Quer sair de alguma fila?")) {
            List<String> nomes = ativas.stream().map(e -> e.get("categoria") + " (" + e.get("quantidade") + ")").toList();
            int e = entrada.escolher("Qual?", nomes);
            if (e == 0) return;
            api.post("/lista-espera/" + Tela.num(ativas.get(e - 1), "id") + "/cancelamento", Map.of());
            Tela.ok("Inscrição cancelada.");
        }
    }
}
