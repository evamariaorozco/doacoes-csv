package br.infnet.doacoes.cli;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Base dos menus por perfil: mostra as opções, chama a ação e trata os erros da API. */
public abstract class Menu {
    protected final ClienteApi api;
    protected final Entrada entrada;
    protected final Map<String, Object> usuario;
    private final Map<String, Runnable> opcoes = new LinkedHashMap<>();

    protected Menu(ClienteApi api, Entrada entrada, Map<String, Object> usuario) {
        this.api = api;
        this.entrada = entrada;
        this.usuario = usuario;
    }

    protected void opcao(String descricao, Runnable acao) {
        opcoes.put(descricao, acao);
    }

    protected abstract String nomeDoPerfil();

    /** Repete o menu até o usuário escolher sair. */
    public void executar() {
        List<String> nomes = new ArrayList<>(opcoes.keySet());
        while (true) {
            Tela.titulo(nomeDoPerfil() + " | " + usuario.get("nome"));
            for (int i = 0; i < nomes.size(); i++) System.out.printf("  %d) %s%n", i + 1, nomes.get(i));
            System.out.println("  0) Sair da conta");
            int escolha = entrada.inteiro("Opção", 0, nomes.size());
            if (escolha == 0) return;
            try {
                opcoes.get(nomes.get(escolha - 1)).run();
            } catch (ClienteApi.FalhaApi e) {
                Tela.erro(e.getMessage());
            }
            entrada.pausar();
        }
    }

    // ---- ações usadas por mais de um perfil

    protected void consultarEstoque() {
        Tela.titulo("Estoque disponível");
        List<Map<String, Object>> categorias = api.getLista("/categorias");
        List<String> nomes = new ArrayList<>();
        for (Map<String, Object> c : categorias) nomes.add(c.get("nome") + " (" + c.get("disponiveis") + " disponíveis)");
        nomes.add("Todas as categorias");
        int e = entrada.escolher("Qual categoria?", nomes);
        if (e == 0) return;
        String caminho = e <= categorias.size() ? "/estoque?categoriaId=" + Tela.num(categorias.get(e - 1), "id") : "/estoque";
        List<Map<String, Object>> itens = api.getLista(caminho);
        List<List<String>> linhas = new ArrayList<>();
        for (Map<String, Object> i : itens) {
            linhas.add(List.of(Tela.txt(i, "codigo"), Tela.txt(i, "tipo"), Tela.txt(i, "marca"), Tela.txt(i, "categoria"),
                    Tela.status(i.get("estadoConservacao")), Tela.txt(i, "classificacaoUso")));
        }
        Tela.tabela(List.of("Código", "Tipo", "Marca", "Categoria", "Estado", "Uso"), linhas);
        if (itens.isEmpty()) Tela.info("Não há equipamentos disponíveis agora.");
    }

    protected void verNotificacoes() {
        Tela.titulo("Minhas notificações");
        List<Map<String, Object>> notificacoes = api.getLista("/me/notificacoes");
        if (notificacoes.isEmpty()) Tela.info("Nenhuma notificação.");
        for (Map<String, Object> n : notificacoes) {
            Tela.info(Tela.txt(n, "dataEnvio") + "  " + Tela.txt(n, "mensagem"));
        }
    }

    protected List<Map<String, Object>> categorias() {
        return api.getLista("/categorias");
    }

    protected Map<String, Object> escolherCategoria(String pergunta) {
        List<Map<String, Object>> cats = categorias();
        List<String> nomes = new ArrayList<>();
        for (Map<String, Object> c : cats) nomes.add(c.get("nome") + " (" + c.get("disponiveis") + " disponíveis)");
        int e = entrada.escolher(pergunta, nomes);
        return e == 0 ? null : cats.get(e - 1);
    }
}
