package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.*;

import java.time.LocalDate;
import java.util.*;

/** UC06 - Solicitar Equipamentos, UC08 - Analisar Solicitação e UC09 - Registrar Entrega. */
public class SolicitacaoService {
    private final BaseDados base;
    private final NotificacaoService notificacao;
    private final ListaEsperaService listaEspera;

    public SolicitacaoService(BaseDados base, NotificacaoService notificacao, ListaEsperaService listaEspera) {
        this.base = base;
        this.notificacao = notificacao;
        this.listaEspera = listaEspera;
    }

    /** UC06 - A1: categorias cuja quantidade pedida supera o disponível (categoria -> falta). */
    public Map<Long, Integer> verificarFaltas(List<PedidoItem> itens) {
        Map<Long, Integer> faltas = new LinkedHashMap<>();
        for (PedidoItem p : itens) {
            long disponivel = base.contarDisponiveis(p.categoriaId());
            if (p.quantidade() > disponivel) faltas.put(p.categoriaId(), (int) (p.quantidade() - disponivel));
        }
        return faltas;
    }

    /** UC06 - A3: pedido anterior ainda não concluído. */
    public boolean possuiSolicitacaoEmAberto(Long solicitanteId) {
        return base.solicitacoes.stream().anyMatch(s -> s.getSolicitanteId().equals(solicitanteId) && s.isEmAberto());
    }

    /** UC06 - passos 1 a 8 (inclui o UC07). */
    public Solicitacao solicitar(Long solicitanteId, String justificativa, List<PedidoItem> itens) {
        Solicitante solicitante = base.usuario(solicitanteId, Solicitante.class);
        if (!solicitante.podeSolicitar()) {
            throw new RegraNegocioException("Cadastro inativo ou não validado: regularize o cadastro (UC06 - A2).");
        }
        Solicitacao s = Solicitacao.nova(solicitanteId, justificativa);
        long proximoId = base.proximoIdItemSolicitacao();
        for (PedidoItem p : itens) {
            base.categoria(p.categoriaId());
            s.adicionarItem(new ItemSolicitacao(proximoId++, null, p.categoriaId(), p.quantidade(), 0));
        }
        s.enviar(base.proximoCodigo("SOL", base.solicitacoes, Solicitacao::getNumero));
        base.solicitacoes.add(s);
        itens.forEach(p -> listaEspera.registrarAtendimento(solicitanteId, p.categoriaId()));
        notificacao.notificarSolicitacaoPendente(s);
        base.salvar();
        return s;
    }

    /** Solicitações de um solicitante (acompanhamento). */
    public List<Solicitacao> listarPorSolicitante(Long solicitanteId) {
        return base.solicitacoes.stream().filter(s -> s.getSolicitanteId().equals(solicitanteId)).toList();
    }

    /** UC09 - passo 1: solicitações com equipamentos esperando entrega. */
    public List<Solicitacao> listarAprovadas() {
        return base.solicitacoes.stream().filter(Solicitacao::isAprovada).toList();
    }

    /** UC08 - passo 1. */
    public List<Solicitacao> listarPendentes() {
        return base.solicitacoes.stream().filter(s -> s.getStatus() == StatusSolicitacao.PENDENTE_APROVACAO).toList();
    }

    /**
     * UC08 - passos 2 a 7. O coordenador informa a quantidade aprovada por categoria;
     * categoria ausente no mapa é recusada (zero). A2: aprovação parcial exige motivo.
     */
    public Solicitacao analisar(String numero, Long coordenadorId, Map<Long, Integer> aprovadas, String motivo) {
        base.usuario(coordenadorId, Coordenador.class);
        Solicitacao s = base.solicitacao(numero);
        // A3: confere o estoque de todas as categorias antes de alterar qualquer coisa.
        for (ItemSolicitacao item : s.getItens()) {
            int qtd = aprovadas.getOrDefault(item.getCategoriaId(), 0);
            long disponivel = base.contarDisponiveis(item.getCategoriaId());
            if (qtd > disponivel) {
                throw new RegraNegocioException(String.format(
                        "Estoque alterado: categoria %d tem %d disponível(is) e foram aprovados %d (UC08 - A3).",
                        item.getCategoriaId(), disponivel, qtd));
            }
        }
        for (ItemSolicitacao item : s.getItens()) item.aprovar(aprovadas.getOrDefault(item.getCategoriaId(), 0));
        s.registrarDecisao(coordenadorId, motivo);
        for (ItemSolicitacao item : s.getItens()) reservar(s.getNumero(), item);
        comunicarDecisao(s);
        base.salvar();
        return s;
    }

    /** UC08 - A1. */
    public Solicitacao recusar(String numero, Long coordenadorId, String motivo) {
        base.usuario(coordenadorId, Coordenador.class);
        Solicitacao s = base.solicitacao(numero);
        s.recusar(coordenadorId, motivo);
        comunicarDecisao(s);
        base.salvar();
        return s;
    }

    /** UC09 - passo 2: equipamentos reservados para a solicitação. */
    public List<Equipamento> listarReservados(String numero) {
        base.solicitacao(numero);
        return base.reservadosPara(numero);
    }

    /** UC09 - passos 1 a 7; A1: entrega parcial mantém as demais reservas. RN03: baixa só aqui. */
    public Entrega registrarEntrega(String numero, Long coordenadorId, List<String> codigos,
                                    LocalDate data, String nomeRecebedor) {
        base.usuario(coordenadorId, Coordenador.class);
        Solicitacao s = base.solicitacao(numero);
        List<Equipamento> equipamentos = codigos.stream().map(base::equipamento).toList();
        for (Equipamento e : equipamentos) {
            if (!e.isReservadoPara(numero)) {
                throw new RegraNegocioException("Equipamento " + e.getCodigo() + " não está reservado para " + numero + ".");
            }
        }
        Entrega entrega = new Entrega(base.proximoId(base.entregas, Entrega::getId), numero, coordenadorId, data,
                nomeRecebedor, codigos);
        equipamentos.forEach(Equipamento::darBaixa);
        base.entregas.add(entrega);
        s.registrarEntrega(!base.reservadosPara(numero).isEmpty());
        base.salvar();
        return entrega;
    }

    /** UC09 - A2: não comparecimento. Libera as reservas restantes e avisa a lista de espera. */
    public Solicitacao cancelarSaldo(String numero, Long coordenadorId, String motivo) {
        base.usuario(coordenadorId, Coordenador.class);
        Solicitacao s = base.solicitacao(numero);
        List<Equipamento> reservados = base.reservadosPara(numero);
        Set<Long> categorias = new TreeSet<>();
        reservados.forEach(e -> { e.liberar(); categorias.add(e.getCategoriaId()); });
        boolean houveEntrega = base.entregas.stream().anyMatch(e -> e.getSolicitacaoNumero().equals(numero));
        s.cancelarSaldo(houveEntrega, motivo);
        base.salvar();
        categorias.forEach(listaEspera::verificarDisponibilidade);
        return s;
    }

    /** RN03: reserva os equipamentos aprovados, por ordem de catalogação. */
    private void reservar(String numero, ItemSolicitacao item) {
        base.equipamentos.stream()
                .filter(e -> e.atende(FiltroEstoque.porCategoria(item.getCategoriaId())))
                .sorted(Comparator.comparing(Equipamento::getDataCatalogacao).thenComparing(Equipamento::getCodigo))
                .limit(item.getQuantidadeAprovada())
                .forEach(e -> e.reservar(numero));
    }

    /** UC08 - passo 7. */
    private void comunicarDecisao(Solicitacao s) {
        Usuario solicitante = base.buscarUsuario(s.getSolicitanteId()).orElseThrow();
        String msg = String.format("Sua solicitação %s foi %s (%d de %d equipamento(s))%s.", s.getNumero(),
                s.getStatus().name().toLowerCase().replace('_', ' '), s.getQuantidadeTotalAprovada(),
                s.getQuantidadeTotalSolicitada(), s.getMotivoDecisao() == null ? "" : ". Motivo: " + s.getMotivoDecisao());
        notificacao.notificar(solicitante, s.getNumero(), msg);
    }
}
