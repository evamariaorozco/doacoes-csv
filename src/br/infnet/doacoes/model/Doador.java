package br.infnet.doacoes.model;

/** Pessoa física ou jurídica que doa equipamentos (UC01). */
public class Doador extends Usuario {
    private final String documento;
    private final TipoPessoa tipoPessoa;

    public Doador(Long id, String nome, String email, String telefone, String senhaHash, boolean ativo,
                  String documento, TipoPessoa tipoPessoa) {
        super(id, nome, email, telefone, senhaHash, ativo);
        this.documento = documento;
        this.tipoPessoa = tipoPessoa;
    }

    @Override public Perfil getPerfil() { return Perfil.DOADOR; }
    public String getDocumento() { return documento; }
    public TipoPessoa getTipoPessoa() { return tipoPessoa; }
}
