package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.externo.ServicoNotificacao;
import br.infnet.doacoes.externo.ServicoValidacaoCadastral;

/** Cria e guarda todos os serviços do sistema, ligados à mesma base de dados. */
public class Servicos {
    public final BaseDados base;
    public final NotificacaoService notificacao;
    public final ListaEsperaService listaEspera;
    public final AutenticacaoService autenticacao;
    public final CadastroSolicitanteService cadastro;
    public final DoacaoService doacao;
    public final TriagemService triagem;
    public final CatalogoService catalogo;
    public final SolicitacaoService solicitacao;
    public final RelatorioService relatorio;

    public Servicos(BaseDados base, ServicoNotificacao mensageria, ServicoValidacaoCadastral validador) {
        this.base = base;
        this.notificacao = new NotificacaoService(base, mensageria);
        this.listaEspera = new ListaEsperaService(base, notificacao);
        this.autenticacao = new AutenticacaoService(base);
        this.cadastro = new CadastroSolicitanteService(base, validador);
        this.doacao = new DoacaoService(base);
        this.triagem = new TriagemService(base);
        this.catalogo = new CatalogoService(base, listaEspera);
        this.solicitacao = new SolicitacaoService(base, notificacao, listaEspera);
        this.relatorio = new RelatorioService(base);
    }
}
