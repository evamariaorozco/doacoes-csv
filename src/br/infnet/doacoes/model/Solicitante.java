package br.infnet.doacoes.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Papel comum a quem pede equipamentos. Só existe como Beneficiario ou InstituicaoParceira. */
public abstract class Solicitante extends Usuario {
    private final String endereco;
    private final LocalDate dataCadastro;
    private SituacaoCadastro situacaoCadastro;
    private LocalDateTime dataValidacao;
    private String motivoRejeicao;

    protected Solicitante(Long id, String nome, String email, String telefone, String senhaHash, boolean ativo,
                          String endereco, LocalDate dataCadastro, SituacaoCadastro situacaoCadastro,
                          LocalDateTime dataValidacao, String motivoRejeicao) {
        super(id, nome, email, telefone, senhaHash, ativo);
        if (endereco == null || endereco.isBlank()) throw new RegraNegocioException("O endereço é obrigatório.");
        this.endereco = endereco;
        this.dataCadastro = dataCadastro;
        this.situacaoCadastro = situacaoCadastro;
        this.dataValidacao = dataValidacao;
        this.motivoRejeicao = motivoRejeicao;
    }

    /** CPF (beneficiário) ou CNPJ (instituição), enviado ao Serviço de Validação Cadastral. */
    public abstract String getDocumento();

    public abstract TipoPessoa getTipoPessoa();

    /** MR03 / UC11: registra a resposta do Serviço de Validação Cadastral. */
    public void registrarValidacao(ResultadoValidacao resultado) {
        this.dataValidacao = LocalDateTime.now().withNano(0);
        if (resultado.valido()) {
            this.situacaoCadastro = SituacaoCadastro.VALIDADO;
            this.motivoRejeicao = null;
        } else {
            this.situacaoCadastro = SituacaoCadastro.REJEITADO;
            this.motivoRejeicao = resultado.mensagem();
        }
    }

    /** UC11 - A2: serviço indisponível; o cadastro fica aguardando nova consulta. */
    public void aguardarValidacao() {
        this.situacaoCadastro = SituacaoCadastro.PENDENTE_VALIDACAO;
    }

    /** RN05: só solicita quem está ativo e com cadastro validado (UC06 - A2). */
    public boolean podeSolicitar() {
        return isAtivo() && situacaoCadastro == SituacaoCadastro.VALIDADO;
    }

    public String getEndereco() { return endereco; }
    public LocalDate getDataCadastro() { return dataCadastro; }
    public SituacaoCadastro getSituacaoCadastro() { return situacaoCadastro; }
    public LocalDateTime getDataValidacao() { return dataValidacao; }
    public String getMotivoRejeicao() { return motivoRejeicao; }
}
