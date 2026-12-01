package br.infnet.doacoes.model;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

/** Dados comuns a todas as pessoas que acessam o sistema (UC11 e UC12). */
public abstract class Usuario {
    private final Long id;
    private String nome;
    private String email;
    private String telefone;
    private final String senhaHash;
    private boolean ativo;

    protected Usuario(Long id, String nome, String email, String telefone, String senhaHash, boolean ativo) {
        if (nome == null || nome.isBlank()) throw new RegraNegocioException("O nome é obrigatório.");
        if (email == null || !email.contains("@")) throw new RegraNegocioException("E-mail inválido: " + email);
        this.id = id;
        this.nome = nome;
        this.email = email.toLowerCase();
        this.telefone = telefone;
        this.senhaHash = senhaHash;
        this.ativo = ativo;
    }

    /** Gera o hash SHA-256 da senha; a senha em texto nunca é armazenada. */
    public static String gerarHash(String senha) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(senha.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    /** UC12: confere e-mail e senha. Usuário inativo não acessa o sistema. */
    public boolean autenticar(String email, String senha) {
        return ativo && this.email.equalsIgnoreCase(email) && senhaHash.equals(gerarHash(senha));
    }

    public void desativar() { this.ativo = false; }

    public abstract Perfil getPerfil();

    public Long getId() { return id; }
    public String getNome() { return nome; }
    public String getEmail() { return email; }
    public String getTelefone() { return telefone; }
    public String getSenhaHash() { return senhaHash; }
    public boolean isAtivo() { return ativo; }

    @Override
    public String toString() {
        return String.format("%s[%d] %s <%s>", getPerfil(), id, nome, email);
    }
}
