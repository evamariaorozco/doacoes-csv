package br.infnet.doacoes;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.externo.ServicoNotificacaoConsole;
import br.infnet.doacoes.externo.ValidacaoCadastralLocal;
import br.infnet.doacoes.model.*;
import br.infnet.doacoes.servico.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

/**
 * TP4 - demonstração do ciclo completo do sistema, caso de uso por caso de uso.
 * O Main faz o papel da fronteira (tela de linha de comando) dos diagramas de sequência:
 * recebe a ação do ator e chama a classe de controle (serviço) correspondente.
 *
 * Uso: java br.infnet.doacoes.Main [pasta-de-dados] [--reiniciar]
 * --reiniciar copia os dados de dados-iniciais/ antes de rodar.
 */
public class Main {
    private static final Long MARTA = 1L, RAFAEL = 2L, CARLOS = 3L;

    public static void main(String[] args) throws IOException {
        Path pasta = Path.of(Stream.of(args).filter(a -> !a.startsWith("--")).findFirst().orElse("dados-demo"));
        if (List.of(args).contains("--reiniciar") || !Files.exists(pasta.resolve("usuarios.csv"))) {
            reiniciar(Path.of("dados-iniciais"), pasta);
        }

        BaseDados base = BaseDados.carregar(pasta);
        ServicoNotificacaoConsole mensageria = new ServicoNotificacaoConsole();
        ValidacaoCadastralLocal validador = new ValidacaoCadastralLocal();
        NotificacaoService notificacao = new NotificacaoService(base, mensageria);
        ListaEsperaService listaEspera = new ListaEsperaService(base, notificacao);
        AutenticacaoService autenticacao = new AutenticacaoService(base);
        CadastroSolicitanteService cadastro = new CadastroSolicitanteService(base, validador);
        DoacaoService doacoes = new DoacaoService(base);
        TriagemService triagem = new TriagemService(base);
        CatalogoService catalogo = new CatalogoService(base, listaEspera);
        SolicitacaoService solicitacoes = new SolicitacaoService(base, notificacao, listaEspera);
        RelatorioService relatorios = new RelatorioService(base);

        titulo("Carga dos arquivos CSV");
        System.out.printf("  %d usuários, %d categorias, %d equipamentos, %d solicitações%n",
                base.usuarios.size(), base.categorias.size(), base.equipamentos.size(), base.solicitacoes.size());

        titulo("UC12 - Autenticar Usuário");
        System.out.println("  Login: " + autenticacao.autenticar("marta.lima@ong.org", "coord123"));
        tentar(() -> autenticacao.autenticar("marta.lima@ong.org", "senha-errada"));

        titulo("UC11 - Cadastrar Solicitante (MR03: validação obrigatória do documento)");
        Beneficiario lucas = cadastro.cadastrarBeneficiario(new DadosCadastro("Lucas Almeida",
                "lucas.almeida@email.com", "(21) 97777-0013", "lucas123", "Rua C, 7 - São Gonçalo/RJ"),
                "246.813.579-28", LocalDate.of(2006, 3, 14));
        System.out.println("  " + lucas + " -> " + lucas.getSituacaoCadastro());
        InstituicaoParceira projeto = cadastro.cadastrarInstituicao(new DadosCadastro("Projeto Bits do Bem",
                "bits@email.com", null, "bits123", "Av. Central, 50 - Niterói/RJ"),
                "11.222.333/0001-00", "Associação Bits do Bem", "Paulo Reis");
        System.out.println("  " + projeto + " -> " + projeto.getSituacaoCadastro() + " (" + projeto.getMotivoRejeicao() + ")");
        validador.simularIndisponibilidade(true);
        Beneficiario bia = cadastro.cadastrarBeneficiario(new DadosCadastro("Beatriz Nunes", "bia.nunes@email.com",
                null, "bia123", "Rua D, 3 - Belford Roxo/RJ"), "529.982.247-25", null);
        System.out.println("  A2 - serviço fora do ar: " + bia + " -> " + bia.getSituacaoCadastro());
        validador.simularIndisponibilidade(false);
        System.out.println("  A2 - nova consulta: " + cadastro.revalidarPendentes() + " cadastro(s) revalidado(s) -> "
                + bia.getSituacaoCadastro());
        tentar(() -> cadastro.cadastrarBeneficiario(new DadosCadastro("Outro", "outro@email.com", null, "x",
                "Rua E, 1"), "246.813.579-28", null));

        titulo("UC05 - Consultar Estoque Disponível");
        catalogo.consultarEstoque(FiltroEstoque.semFiltros()).forEach(e -> System.out.println("  " + e));
        System.out.println("  Disponível por categoria: " + nomes(base, catalogo.disponibilidadePorCategoria()));

        titulo("UC06 - Solicitar Equipamentos (MR01: vários itens) + UC16 - Lista de Espera (MR02)");
        List<PedidoItem> pedido = List.of(new PedidoItem(1L, 1), new PedidoItem(3L, 1));
        Map<Long, Integer> faltas = solicitacoes.verificarFaltas(pedido);
        System.out.println("  A1 - faltam itens nas categorias: " + nomes(base, faltas));
        EntradaListaEspera espera = listaEspera.inscrever(lucas.getId(), 3L, 1);
        System.out.println("  Lucas entra na lista de espera: " + espera);
        mensageria.simularFalhas(1);
        Solicitacao sol4 = solicitacoes.solicitar(lucas.getId(), "Começando curso de programação; preciso de mouse",
                List.of(new PedidoItem(1L, 1)));
        System.out.println("  Registrada: " + sol4);
        System.out.println("  UC07 - A1: " + notificacao.reenviarPendentes() + " notificação(ões) reenviada(s)");
        tentar(() -> solicitacoes.solicitar(projeto.getId(), "Laboratório", List.of(new PedidoItem(2L, 5))));

        titulo("UC01 - Registrar Doação");
        tentar(() -> doacoes.registrarDoacao(CARLOS, null, List.of()));
        Doacao doacao = doacoes.registrarDoacao(CARLOS, null, List.of(
                new DadosItemDoacao("Teclado", "Logitech", "Teclado ABNT2 funcionando", 1),
                new DadosItemDoacao("Mouse", "Multilaser", "Dois mouses USB iguais", 2),
                new DadosItemDoacao("Monitor", "LG", "Monitor 21 polegadas", 1),
                new DadosItemDoacao("HD externo", "Seagate", "Não liga", 1)));
        System.out.println("  " + doacao);
        doacao.getItens().forEach(i -> System.out.println("    " + i));

        titulo("UC02 - Realizar Triagem");
        List<ItemDoacao> pendentes = triagem.listarPendentes(doacao.getProtocolo());
        Long teclado = pendentes.get(0).getId(), mouse = pendentes.get(1).getId(),
                monitor = pendentes.get(2).getId(), hd = pendentes.get(3).getId();
        tentar(() -> triagem.registrarTriagem(hd, RAFAEL, "Não liga", EstadoConservacao.INSERVIVEL, Parecer.APROVADO));
        triagem.registrarTriagem(teclado, RAFAEL, "Todas as teclas respondem", EstadoConservacao.BOM, Parecer.APROVADO);
        triagem.registrarTriagem(mouse, RAFAEL, "Cliques e sensor ok", EstadoConservacao.NOVO, Parecer.APROVADO);
        triagem.registrarTriagem(monitor, RAFAEL, "Imagem sem falhas", EstadoConservacao.BOM, Parecer.APROVADO);
        triagem.registrarTriagem(hd, RAFAEL, "Não liga", EstadoConservacao.INSERVIVEL, Parecer.REPROVADO);
        doacao.getItens().forEach(i -> System.out.println("    " + i));
        System.out.println("  Doação: " + doacao.getStatus());

        titulo("UC03 - Registrar Descarte");
        Descarte descarte = triagem.registrarDescarte(hd, RAFAEL, "Placa queimada", "Ecoponto de lixo eletrônico");
        System.out.println("  Descarte " + descarte.getId() + " -> " + descarte.getDestinacao());
        tentar(() -> catalogo.catalogar(hd, RAFAEL, new DadosCatalogacao("HD externo", "Armazenamento", 4L,
                "Seagate", "Uso geral")));

        titulo("UC04 - Catalogar Equipamento (dispara o UC16 para a lista de espera)");
        tentar(() -> catalogo.catalogar(teclado, RAFAEL, new DadosCatalogacao("Teclado", null, 1L, "Logitech", null)));
        imprimir(catalogo.catalogar(teclado, RAFAEL, new DadosCatalogacao("Teclado", "Entrada de dados", 1L,
                "Logitech", "Estudo")));
        imprimir(catalogo.catalogar(mouse, RAFAEL, new DadosCatalogacao("Mouse", "Entrada de dados", 1L,
                "Multilaser", "Estudo")));
        imprimir(catalogo.catalogar(monitor, RAFAEL, new DadosCatalogacao("Monitor", "Exibição", 3L, "LG", "Estudo")));
        System.out.println("  Lista de espera: " + espera);
        System.out.println("  Doação: " + doacao);

        titulo("UC06 - Lucas solicita o monitor avisado pela lista de espera");
        if (solicitacoes.possuiSolicitacaoEmAberto(lucas.getId())) {
            System.out.println("  A3 - alerta: Lucas já tem solicitação em aberto; ele confirma o novo pedido.");
        }
        Solicitacao sol5 = solicitacoes.solicitar(lucas.getId(), "Monitor para estudar à noite",
                List.of(new PedidoItem(3L, 1)));
        System.out.println("  Registrada: " + sol5);
        System.out.println("  Lista de espera: " + espera);

        titulo("UC08 - Analisar Solicitação");
        solicitacoes.listarPendentes().forEach(s -> System.out.println("  pendente: " + s));
        System.out.println("  Disponível por categoria: " + nomes(base, catalogo.disponibilidadePorCategoria()));
        tentar(() -> solicitacoes.analisar("SOL-0002", MARTA, Map.of(1L, 2), null));
        System.out.println("  " + solicitacoes.analisar("SOL-0002", MARTA, Map.of(1L, 2),
                "Limite de 2 periféricos por beneficiário"));
        tentar(() -> solicitacoes.analisar("SOL-0004", MARTA, Map.of(1L, 3), null));
        System.out.println("  " + solicitacoes.analisar("SOL-0004", MARTA, Map.of(1L, 1), null));
        System.out.println("  " + solicitacoes.analisar("SOL-0003", MARTA, Map.of(2L, 1), null));
        System.out.println("  " + solicitacoes.analisar("SOL-0005", MARTA, Map.of(3L, 1), null));

        titulo("UC09 - Registrar Entrega");
        solicitacoes.registrarEntrega("SOL-0003", MARTA, List.of("EQ-0002"), LocalDate.now(), "Ana Costa");
        System.out.println("  " + base.solicitacao("SOL-0003"));
        solicitacoes.registrarEntrega("SOL-0001", MARTA, List.of("EQ-0003"), LocalDate.now(), "Helena Dias");
        System.out.println("  " + base.solicitacao("SOL-0001"));
        tentar(() -> solicitacoes.registrarEntrega("SOL-0002", MARTA, List.of("EQ-0005"), LocalDate.now(), "João"));
        solicitacoes.registrarEntrega("SOL-0002", MARTA, List.of("EQ-0001"), LocalDate.now(), "João Pereira");
        System.out.println("  A1 - entrega parcial: " + base.solicitacao("SOL-0002"));
        System.out.println("  A2 - não comparecimento: " + solicitacoes.cancelarSaldo("SOL-0002", MARTA,
                "Beneficiário não retornou para retirar o segundo item"));

        titulo("UC10 - Consultar Histórico e Gerar Relatórios");
        Relatorio r = relatorios.gerar(LocalDate.of(2026, 10, 1), LocalDate.now());
        System.out.printf("  Período %s a %s%n", r.inicio(), r.fim());
        System.out.printf("  Doações: %d | itens recebidos: %d | descartados: %d | catalogados: %d | entregues: %d%n",
                r.doacoesRecebidas(), r.itensRecebidos(), r.itensDescartados(), r.equipamentosCatalogados(),
                r.equipamentosEntregues());
        r.entregasPorSolicitante().forEach((nome, qtd) -> System.out.printf("    %-28s %d equipamento(s)%n", nome, qtd));
        System.out.println("  A1 - período sem registros: " + relatorios.gerar(LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31)).vazio());
        System.out.println("  A2 - ciclo do EQ-0009:");
        relatorios.cicloDoEquipamento("EQ-0009").forEach(e -> System.out.println("    - " + e));

        titulo("Estoque disponível ao final");
        catalogo.consultarEstoque(FiltroEstoque.semFiltros()).forEach(e -> System.out.println("  " + e));
        System.out.println("  Arquivos gravados em: " + pasta);
    }

    private static void reiniciar(Path origem, Path destino) throws IOException {
        Files.createDirectories(destino);
        try (Stream<Path> arquivos = Files.list(destino)) {
            for (Path p : arquivos.filter(p -> p.toString().endsWith(".csv")).toList()) Files.delete(p);
        }
        try (Stream<Path> arquivos = Files.list(origem)) {
            for (Path p : arquivos.toList()) {
                Files.copy(p, destino.resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            }
        }
    }

    /** Executa uma ação que deve ser bloqueada por regra de negócio e mostra a mensagem. */
    private static void tentar(Runnable acao) {
        try {
            acao.run();
            System.out.println("  (esperava bloqueio, mas a ação foi aceita)");
        } catch (RegraNegocioException e) {
            System.out.println("  Bloqueado: " + e.getMessage());
        }
    }

    private static void imprimir(List<Equipamento> lista) {
        lista.forEach(e -> System.out.println("  Catalogado: " + e));
    }

    private static String nomes(BaseDados base, Map<Long, ? extends Number> mapa) {
        StringBuilder sb = new StringBuilder();
        mapa.forEach((id, qtd) -> sb.append(sb.length() == 0 ? "" : ", ")
                .append(base.categoria(id).getNome()).append("=").append(qtd));
        return sb.toString();
    }

    private static void titulo(String texto) {
        System.out.println();
        System.out.println("== " + texto + " ==");
    }
}
