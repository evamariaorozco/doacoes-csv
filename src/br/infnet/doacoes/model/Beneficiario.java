package br.infnet.doacoes.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

/** Pessoa física em situação de vulnerabilidade socioeconômica. */
public class Beneficiario extends Solicitante {
    private final String cpf;
    private final LocalDate dataNascimento;

    public Beneficiario(Long id, String nome, String email, String telefone, String senhaHash, boolean ativo,
                        String endereco, LocalDate dataCadastro, SituacaoCadastro situacao,
                        LocalDateTime dataValidacao, String motivoRejeicao,
                        String cpf, LocalDate dataNascimento) {
        super(id, nome, email, telefone, senhaHash, ativo, endereco, dataCadastro, situacao,
                dataValidacao, motivoRejeicao);
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
    }

    @Override public Perfil getPerfil() { return Perfil.BENEFICIARIO; }
    @Override public String getDocumento() { return cpf; }
    @Override public TipoPessoa getTipoPessoa() { return TipoPessoa.FISICA; }
    public String getCpf() { return cpf; }
    public LocalDate getDataNascimento() { return dataNascimento; }
}
