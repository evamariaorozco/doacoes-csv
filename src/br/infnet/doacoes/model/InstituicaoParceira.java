package br.infnet.doacoes.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Escola, projeto social ou associação que recebe equipamentos em lote. */
public class InstituicaoParceira extends Solicitante {
    private final String cnpj;
    private final String razaoSocial;
    private final String responsavel;

    public InstituicaoParceira(Long id, String nome, String email, String telefone, String senhaHash,
                               boolean ativo, String endereco, LocalDate dataCadastro, SituacaoCadastro situacao,
                               LocalDateTime dataValidacao, String motivoRejeicao,
                               String cnpj, String razaoSocial, String responsavel) {
        super(id, nome, email, telefone, senhaHash, ativo, endereco, dataCadastro, situacao,
                dataValidacao, motivoRejeicao);
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.responsavel = responsavel;
    }

    @Override public Perfil getPerfil() { return Perfil.INSTITUICAO_PARCEIRA; }
    @Override public String getDocumento() { return cnpj; }
    @Override public TipoPessoa getTipoPessoa() { return TipoPessoa.JURIDICA; }
    public String getCnpj() { return cnpj; }
    public String getRazaoSocial() { return razaoSocial; }
    public String getResponsavel() { return responsavel; }
}
