package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.model.RegraNegocioException;
import br.infnet.doacoes.model.Usuario;

/** UC12 - Autenticar Usuário. */
public class AutenticacaoService {
    private final BaseDados base;

    public AutenticacaoService(BaseDados base) { this.base = base; }

    public Usuario autenticar(String email, String senha) {
        return base.buscarUsuarioPorEmail(email)
                .filter(u -> u.autenticar(email, senha))
                .orElseThrow(() -> new RegraNegocioException("E-mail ou senha inválidos, ou usuário inativo."));
    }
}
