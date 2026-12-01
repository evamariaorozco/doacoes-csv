package br.infnet.doacoes.api;

import br.infnet.doacoes.model.Perfil;
import br.infnet.doacoes.model.RegraNegocioException;
import br.infnet.doacoes.model.Usuario;
import br.infnet.doacoes.servico.DadosCadastro;
import br.infnet.doacoes.servico.Servicos;

import java.util.Map;

/** Login (UC12), cadastro de solicitante (UC11) e notificações (UC07). */
public final class RotasAcesso {
    private RotasAcesso() { }

    public static void registrar(Roteador r, Servicos s, Sessoes sessoes, Conversor c) {
        r.publica("POST", "/login", 200, req -> {
            Usuario u;
            try {
                u = s.autenticacao.autenticar(req.texto("email"), req.texto("senha"));
            } catch (RegraNegocioException e) {
                throw new ErroApi(401, e.getMessage());
            }
            return Map.of("token", sessoes.abrir(u.getId()), "usuario", c.usuario(u));
        });

        r.publica("POST", "/cadastro/beneficiario", 201, req -> c.usuario(s.cadastro.cadastrarBeneficiario(
                dados(req), req.texto("cpf"), req.dataOpcional("dataNascimento"))));

        r.publica("POST", "/cadastro/instituicao", 201, req -> c.usuario(s.cadastro.cadastrarInstituicao(
                dados(req), req.texto("cnpj"), req.texto("razaoSocial"), req.textoOpcional("responsavel"))));

        r.post("/cadastro/revalidacao", req -> Map.of("revalidados", s.cadastro.revalidarPendentes()),
                Perfil.COORDENADOR);

        r.get("/me", req -> c.usuario(req.usuario()), Roteador.QUALQUER_LOGADO);

        r.get("/me/notificacoes", req -> c.lista(s.notificacao.listarDoUsuario(req.usuario().getId()), c::notificacao),
                Roteador.QUALQUER_LOGADO);

        r.post("/notificacoes/reenvio", req -> {
            int enviadas = s.notificacao.reenviarPendentes();
            s.base.salvar();
            return Map.of("reenviadas", enviadas);
        }, Perfil.COORDENADOR);
    }

    private static DadosCadastro dados(Requisicao req) {
        return new DadosCadastro(req.texto("nome"), req.texto("email"), req.textoOpcional("telefone"),
                req.texto("senha"), req.texto("endereco"));
    }
}
