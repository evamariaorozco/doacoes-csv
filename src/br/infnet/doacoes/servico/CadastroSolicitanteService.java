package br.infnet.doacoes.servico;

import br.infnet.doacoes.csv.BaseDados;
import br.infnet.doacoes.externo.ServicoIndisponivelException;
import br.infnet.doacoes.externo.ServicoValidacaoCadastral;
import br.infnet.doacoes.model.*;

import java.time.LocalDate;

/** UC11 - Cadastrar Solicitante, com validação obrigatória do documento (MR03). */
public class CadastroSolicitanteService {
    private final BaseDados base;
    private final ServicoValidacaoCadastral validacao;

    public CadastroSolicitanteService(BaseDados base, ServicoValidacaoCadastral validacao) {
        this.base = base;
        this.validacao = validacao;
    }

    public Beneficiario cadastrarBeneficiario(DadosCadastro d, String cpf, LocalDate dataNascimento) {
        cpf = somenteDigitos(cpf);
        verificarDuplicidade(d.email(), cpf);
        Beneficiario b = new Beneficiario(novoId(), d.nome(), d.email(), d.telefone(), Usuario.gerarHash(d.senha()),
                true, d.endereco(), LocalDate.now(), SituacaoCadastro.PENDENTE_VALIDACAO, null, null,
                cpf, dataNascimento);
        return registrar(b);
    }

    public InstituicaoParceira cadastrarInstituicao(DadosCadastro d, String cnpj, String razaoSocial,
                                                    String responsavel) {
        cnpj = somenteDigitos(cnpj);
        verificarDuplicidade(d.email(), cnpj);
        InstituicaoParceira i = new InstituicaoParceira(novoId(), d.nome(), d.email(), d.telefone(),
                Usuario.gerarHash(d.senha()), true, d.endereco(), LocalDate.now(),
                SituacaoCadastro.PENDENTE_VALIDACAO, null, null, cnpj, razaoSocial, responsavel);
        return registrar(i);
    }

    /** UC11 - A2: reconsulta os cadastros que ficaram pendentes por indisponibilidade do serviço. */
    public int revalidarPendentes() {
        int revalidados = 0;
        for (Usuario u : base.usuarios) {
            if (u instanceof Solicitante s && s.getSituacaoCadastro() == SituacaoCadastro.PENDENTE_VALIDACAO) {
                validar(s);
                if (s.getSituacaoCadastro() != SituacaoCadastro.PENDENTE_VALIDACAO) revalidados++;
            }
        }
        base.salvar();
        return revalidados;
    }

    private <T extends Solicitante> T registrar(T solicitante) {
        validar(solicitante);
        base.usuarios.add(solicitante);
        base.salvar();
        return solicitante;
    }

    private void validar(Solicitante s) {
        try {
            s.registrarValidacao(validacao.validar(s.getDocumento(), s.getTipoPessoa()));
        } catch (ServicoIndisponivelException e) {
            s.aguardarValidacao();
        }
    }

    /** UC11 - A1: documento ou e-mail já cadastrado. */
    private void verificarDuplicidade(String email, String documento) {
        if (base.buscarUsuarioPorEmail(email).isPresent()) {
            throw new RegraNegocioException("E-mail já cadastrado: " + email);
        }
        if (base.existeDocumento(documento)) {
            throw new RegraNegocioException("Documento já cadastrado: " + documento);
        }
    }

    /** O documento é gravado só com dígitos, para que a máscara não esconda duplicidades. */
    private static String somenteDigitos(String documento) {
        return documento == null ? "" : documento.replaceAll("\\D", "");
    }

    private Long novoId() { return base.proximoId(base.usuarios, Usuario::getId); }
}
