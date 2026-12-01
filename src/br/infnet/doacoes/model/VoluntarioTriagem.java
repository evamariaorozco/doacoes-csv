package br.infnet.doacoes.model;

/** Voluntário que recebe, testa, descarta e cataloga os itens (UC02, UC03 e UC04). */
public class VoluntarioTriagem extends Usuario {
    private final String matricula;

    public VoluntarioTriagem(Long id, String nome, String email, String telefone, String senhaHash,
                             boolean ativo, String matricula) {
        super(id, nome, email, telefone, senhaHash, ativo);
        this.matricula = matricula;
    }

    @Override public Perfil getPerfil() { return Perfil.VOLUNTARIO_TRIAGEM; }
    public String getMatricula() { return matricula; }
}
