package br.infnet.doacoes.model;

/** Responsável pela gestão da operação (UC07 a UC10, UC16). */
public class Coordenador extends Usuario {
    private final String matricula;

    public Coordenador(Long id, String nome, String email, String telefone, String senhaHash,
                       boolean ativo, String matricula) {
        super(id, nome, email, telefone, senhaHash, ativo);
        this.matricula = matricula;
    }

    @Override public Perfil getPerfil() { return Perfil.COORDENADOR; }
    public String getMatricula() { return matricula; }
}
