package br.infnet.doacoes.csv;

import br.infnet.doacoes.model.*;

import java.nio.file.Path;
import java.util.List;

/**
 * Todos os perfis ficam em um único arquivo (tabela única por hierarquia).
 * A coluna "perfil" indica a subclasse; colunas que não se aplicam ficam vazias.
 */
public class UsuarioCsv extends CsvRepository<Usuario> {
    public UsuarioCsv(Path arquivo) { super(arquivo); }

    @Override
    protected String[] cabecalho() {
        return new String[]{"id", "perfil", "nome", "email", "telefone", "senhaHash", "ativo", "documento",
                "tipoPessoa", "matricula", "endereco", "dataCadastro", "situacaoCadastro", "dataValidacao",
                "motivoRejeicao", "dataNascimento", "razaoSocial", "responsavel"};
    }

    @Override
    protected Object[] paraCampos(Usuario u) {
        Object[] c = new Object[cabecalho().length];
        c[0] = u.getId(); c[1] = u.getPerfil(); c[2] = u.getNome(); c[3] = u.getEmail();
        c[4] = u.getTelefone(); c[5] = u.getSenhaHash(); c[6] = u.isAtivo();
        switch (u) {
            case Doador d -> { c[7] = d.getDocumento(); c[8] = d.getTipoPessoa(); }
            case VoluntarioTriagem v -> c[9] = v.getMatricula();
            case Coordenador co -> c[9] = co.getMatricula();
            case Solicitante s -> {
                c[7] = s.getDocumento(); c[8] = s.getTipoPessoa(); c[10] = s.getEndereco();
                c[11] = s.getDataCadastro(); c[12] = s.getSituacaoCadastro(); c[13] = s.getDataValidacao();
                c[14] = s.getMotivoRejeicao();
                if (s instanceof Beneficiario b) c[15] = b.getDataNascimento();
                if (s instanceof InstituicaoParceira i) { c[16] = i.getRazaoSocial(); c[17] = i.getResponsavel(); }
            }
            default -> throw new IllegalArgumentException("Perfil desconhecido: " + u.getClass());
        }
        return c;
    }

    @Override
    protected Usuario deCampos(List<String> f) {
        Long id = Long.parseLong(f.get(0));
        Perfil perfil = Perfil.valueOf(f.get(1));
        String nome = f.get(2), email = f.get(3), tel = CsvUtil.vazioComoNulo(f.get(4)), hash = f.get(5);
        boolean ativo = Boolean.parseBoolean(f.get(6));
        return switch (perfil) {
            case DOADOR -> new Doador(id, nome, email, tel, hash, ativo, f.get(7), TipoPessoa.valueOf(f.get(8)));
            case VOLUNTARIO_TRIAGEM -> new VoluntarioTriagem(id, nome, email, tel, hash, ativo, f.get(9));
            case COORDENADOR -> new Coordenador(id, nome, email, tel, hash, ativo, f.get(9));
            case BENEFICIARIO -> new Beneficiario(id, nome, email, tel, hash, ativo, f.get(10),
                    Conv.data(f.get(11)), SituacaoCadastro.valueOf(f.get(12)), Conv.dataHora(f.get(13)),
                    CsvUtil.vazioComoNulo(f.get(14)), f.get(7), Conv.data(f.get(15)));
            case INSTITUICAO_PARCEIRA -> new InstituicaoParceira(id, nome, email, tel, hash, ativo, f.get(10),
                    Conv.data(f.get(11)), SituacaoCadastro.valueOf(f.get(12)), Conv.dataHora(f.get(13)),
                    CsvUtil.vazioComoNulo(f.get(14)), f.get(7), f.get(16), CsvUtil.vazioComoNulo(f.get(17)));
        };
    }
}
