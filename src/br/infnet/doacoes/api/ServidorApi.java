package br.infnet.doacoes.api;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.csv.PastaDados;
import br.infnet.doacoes.externo.ServicoNotificacaoConsole;
import br.infnet.doacoes.externo.ValidacaoCadastralLocal;
import br.infnet.doacoes.servico.Servicos;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Back-end: API REST que expõe os casos de uso. Usa o servidor HTTP que já vem no JDK.
 *
 * Uso: java br.infnet.doacoes.api.ServidorApi [--reiniciar] [--porta=8080]
 */
public class ServidorApi {

    public static void main(String[] args) throws IOException {
        List<String> opcoes = List.of(args);
        int porta = opcoes.stream().filter(a -> a.startsWith("--porta=")).map(a -> Integer.parseInt(a.substring(8)))
                .findFirst().orElse(8080);
        Path pasta = Path.of("dados");
        PastaDados.preparar(pasta, opcoes.contains("--reiniciar"));

        BaseDados base = BaseDados.carregar(pasta);
        Servicos servicos = new Servicos(base, new ServicoNotificacaoConsole(), new ValidacaoCadastralLocal());
        Sessoes sessoes = new Sessoes();
        Conversor conversor = new Conversor(base);

        Roteador roteador = new Roteador(base, sessoes);
        RotasAcesso.registrar(roteador, servicos, sessoes, conversor);
        RotasEstoque.registrar(roteador, servicos, conversor);
        RotasDoacao.registrar(roteador, servicos, conversor);
        RotasSolicitacao.registrar(roteador, servicos, conversor);
        RotasRelatorio.registrar(roteador, servicos, conversor);
        List<String> rotas = roteador.listarRotas();
        roteador.publica("GET", "/", 200, req -> Map.of(
                "sistema", "API de Doação de Equipamentos Eletrônicos",
                "mensagem", "Este é o back-end. Para usar o sistema, rode a classe br.infnet.doacoes.cli.AppCli.",
                "rotas", rotas));

        HttpServer servidor = HttpServer.create(new InetSocketAddress("localhost", porta), 0);
        servidor.createContext("/", roteador);
        servidor.setExecutor(null); // uma requisição por vez: a base fica em memória e é gravada em CSV
        servidor.start();

        System.out.println("API de Doações rodando em http://localhost:" + porta);
        System.out.println("Dados em: " + pasta.toAbsolutePath());
        System.out.println(roteador.listarRotas().size() + " rotas disponíveis. Pressione Ctrl+C para parar.");
        System.out.println();
    }
}
