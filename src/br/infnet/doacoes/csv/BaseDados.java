package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.*;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Carrega todos os arquivos CSV em memória, religa os objetos compostos
 * (itens de doação e de solicitação) e grava tudo de volta ao fim de cada caso de uso.
 */
public class BaseDados {
    private final UsuarioCsv usuarioCsv;
    private final CategoriaCsv categoriaCsv;
    private final DoacaoCsv doacaoCsv;
    private final ItemDoacaoCsv itemDoacaoCsv;
    private final TriagemCsv triagemCsv;
    private final DescarteCsv descarteCsv;
    private final EquipamentoCsv equipamentoCsv;
    private final SolicitacaoCsv solicitacaoCsv;
    private final ItemSolicitacaoCsv itemSolicitacaoCsv;
    private final EntregaCsv entregaCsv;
    private final NotificacaoCsv notificacaoCsv;
    private final ListaEsperaCsv listaEsperaCsv;

    public final List<Usuario> usuarios;
    public final List<Categoria> categorias;
    public final List<Doacao> doacoes;
    public final List<Triagem> triagens;
    public final List<Descarte> descartes;
    public final List<Equipamento> equipamentos;
    public final List<Solicitacao> solicitacoes;
    public final List<Entrega> entregas;
    public final List<Notificacao> notificacoes;
    public final List<EntradaListaEspera> listaEspera;

    private BaseDados(Path pasta) throws IOException {
        usuarioCsv = new UsuarioCsv(pasta.resolve("usuarios.csv"));
        categoriaCsv = new CategoriaCsv(pasta.resolve("categorias.csv"));
        doacaoCsv = new DoacaoCsv(pasta.resolve("doacoes.csv"));
        itemDoacaoCsv = new ItemDoacaoCsv(pasta.resolve("itens_doacao.csv"));
        triagemCsv = new TriagemCsv(pasta.resolve("triagens.csv"));
        descarteCsv = new DescarteCsv(pasta.resolve("descartes.csv"));
        equipamentoCsv = new EquipamentoCsv(pasta.resolve("equipamentos.csv"));
        solicitacaoCsv = new SolicitacaoCsv(pasta.resolve("solicitacoes.csv"));
        itemSolicitacaoCsv = new ItemSolicitacaoCsv(pasta.resolve("itens_solicitacao.csv"));
        entregaCsv = new EntregaCsv(pasta.resolve("entregas.csv"));
        notificacaoCsv = new NotificacaoCsv(pasta.resolve("notificacoes.csv"));
        listaEsperaCsv = new ListaEsperaCsv(pasta.resolve("lista_espera.csv"));

        usuarios = usuarioCsv.lerTodos();
        categorias = categoriaCsv.lerTodos();
        doacoes = doacaoCsv.lerTodos();
        triagens = triagemCsv.lerTodos();
        descartes = descarteCsv.lerTodos();
        equipamentos = equipamentoCsv.lerTodos();
        solicitacoes = solicitacaoCsv.lerTodos();
        entregas = entregaCsv.lerTodos();
        notificacoes = notificacaoCsv.lerTodos();
        listaEspera = listaEsperaCsv.lerTodos();

        for (ItemDoacao item : itemDoacaoCsv.lerTodos()) {
            buscarDoacao(item.getProtocoloDoacao()).ifPresent(d -> d.vincularItem(item));
        }
        for (ItemSolicitacao item : itemSolicitacaoCsv.lerTodos()) {
            buscarSolicitacao(item.getSolicitacaoNumero()).ifPresent(s -> s.vincularItem(item));
        }
    }

    public static BaseDados carregar(Path pasta) {
        try {
            return new BaseDados(pasta);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Grava todos os arquivos. Chamado ao fim de cada caso de uso. */
    public void salvar() {
        try {
            usuarioCsv.gravarTodos(usuarios);
            categoriaCsv.gravarTodos(categorias);
            doacaoCsv.gravarTodos(doacoes);
            itemDoacaoCsv.gravarTodos(doacoes.stream().flatMap(d -> d.getItens().stream()).toList());
            triagemCsv.gravarTodos(triagens);
            descarteCsv.gravarTodos(descartes);
            equipamentoCsv.gravarTodos(equipamentos);
            solicitacaoCsv.gravarTodos(solicitacoes);
            itemSolicitacaoCsv.gravarTodos(solicitacoes.stream().flatMap(s -> s.getItens().stream()).toList());
            entregaCsv.gravarTodos(entregas);
            notificacaoCsv.gravarTodos(notificacoes);
            listaEsperaCsv.gravarTodos(listaEspera);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    // ---- buscas ----
    public Optional<Usuario> buscarUsuario(Long id) {
        return usuarios.stream().filter(u -> u.getId().equals(id)).findFirst();
    }

    public Optional<Usuario> buscarUsuarioPorEmail(String email) {
        return usuarios.stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    public <T extends Usuario> T usuario(Long id, Class<T> tipo) {
        return buscarUsuario(id).filter(tipo::isInstance).map(tipo::cast)
                .orElseThrow(() -> new RegraNegocioException(tipo.getSimpleName() + " " + id + " não encontrado."));
    }

    public boolean existeDocumento(String documento) {
        return usuarios.stream().anyMatch(u -> u instanceof Solicitante s && s.getDocumento().equals(documento));
    }

    public List<Coordenador> coordenadoresAtivos() {
        return usuarios.stream().filter(u -> u instanceof Coordenador && u.isAtivo()).map(u -> (Coordenador) u).toList();
    }

    public Optional<Doacao> buscarDoacao(String protocolo) {
        return doacoes.stream().filter(d -> protocolo.equals(d.getProtocolo())).findFirst();
    }

    public ItemDoacao itemDoacao(Long id) {
        return doacoes.stream().flatMap(d -> d.getItens().stream()).filter(i -> i.getId().equals(id)).findFirst()
                .orElseThrow(() -> new RegraNegocioException("Item de doação " + id + " não encontrado."));
    }

    public Doacao doacaoDoItem(ItemDoacao item) {
        return buscarDoacao(item.getProtocoloDoacao()).orElseThrow();
    }

    public Optional<Triagem> triagemDoItem(Long itemId) {
        return triagens.stream().filter(t -> t.getItemId().equals(itemId)).reduce((a, b) -> b);
    }

    public Categoria categoria(Long id) {
        return categorias.stream().filter(c -> c.getId().equals(id)).findFirst()
                .orElseThrow(() -> new RegraNegocioException("Categoria " + id + " não encontrada."));
    }

    public Equipamento equipamento(String codigo) {
        return equipamentos.stream().filter(e -> e.getCodigo().equals(codigo)).findFirst()
                .orElseThrow(() -> new RegraNegocioException("Equipamento " + codigo + " não encontrado."));
    }

    public Optional<Solicitacao> buscarSolicitacao(String numero) {
        return solicitacoes.stream().filter(s -> numero.equals(s.getNumero())).findFirst();
    }

    public Solicitacao solicitacao(String numero) {
        return buscarSolicitacao(numero)
                .orElseThrow(() -> new RegraNegocioException("Solicitação " + numero + " não encontrada."));
    }

    public List<Equipamento> reservadosPara(String numero) {
        return equipamentos.stream().filter(e -> e.isReservadoPara(numero)).toList();
    }

    public long contarDisponiveis(Long categoriaId) {
        return equipamentos.stream().filter(e -> e.atende(FiltroEstoque.porCategoria(categoriaId))).count();
    }

    // ---- geração de identificadores ----
    public <T> long proximoId(List<T> lista, Function<T, Long> id) {
        return lista.stream().map(id).filter(v -> v != null).mapToLong(Long::longValue).max().orElse(0) + 1;
    }

    public long proximoIdItemDoacao() {
        List<ItemDoacao> todos = new ArrayList<>();
        doacoes.forEach(d -> todos.addAll(d.getItens()));
        return proximoId(todos, ItemDoacao::getId);
    }

    public long proximoIdItemSolicitacao() {
        List<ItemSolicitacao> todos = new ArrayList<>();
        solicitacoes.forEach(s -> todos.addAll(s.getItens()));
        return proximoId(todos, ItemSolicitacao::getId);
    }

    /** Gera códigos sequenciais como EQ-0007, SOL-0004 e DOA-0001. */
    public <T> String proximoCodigo(String prefixo, List<T> lista, Function<T, String> codigo) {
        int maior = lista.stream().map(codigo).filter(c -> c != null && c.startsWith(prefixo + "-"))
                .mapToInt(c -> Integer.parseInt(c.substring(prefixo.length() + 1))).max().orElse(0);
        return String.format("%s-%04d", prefixo, maior + 1);
    }
}
