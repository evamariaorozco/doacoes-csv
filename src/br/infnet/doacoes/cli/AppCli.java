package br.infnet.doacoes.cli;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Front-end: interface de linha de comando que conversa com a API REST.
 *
 * Uso: java br.infnet.doacoes.cli.AppCli [http://localhost:8080]
 */
public class AppCli {

    public static void main(String[] args) {
        String endereco = args.length > 0 ? args[0] : "http://localhost:8080";
        ClienteApi api = new ClienteApi(endereco);
        Entrada entrada = new Entrada();

        System.out.println("==============================================");
        System.out.println("  Doação de Equipamentos Eletrônicos");
        System.out.println("  Reaproveitar tecnologia para quem precisa");
        System.out.println("==============================================");

        while (true) {
            int opcao = entrada.escolherInicial();
            try {
                switch (opcao) {
                    case 1 -> entrar(api, entrada);
                    case 2 -> cadastrar(api, entrada, false);
                    case 3 -> cadastrar(api, entrada, true);
                    default -> {
                        System.out.println("Até logo!");
                        return;
                    }
                }
            } catch (ClienteApi.FalhaApi e) {
                Tela.erro(e.getMessage());
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void entrar(ClienteApi api, Entrada entrada) {
        Tela.titulo("Entrar");
        String email = entrada.texto("E-mail");
        String senha = entrada.texto("Senha");
        Map<String, Object> resp = api.postObjeto("/login", Map.of("email", email, "senha", senha));
        api.entrar(resp.get("token").toString());
        Map<String, Object> usuario = (Map<String, Object>) resp.get("usuario");
        Tela.ok("Bem-vindo(a), " + usuario.get("nome") + "!");

        Menu menu = switch (usuario.get("perfil").toString()) {
            case "DOADOR" -> new MenuDoador(api, entrada, usuario);
            case "VOLUNTARIO_TRIAGEM" -> new MenuVoluntario(api, entrada, usuario);
            case "COORDENADOR" -> new MenuCoordenador(api, entrada, usuario);
            default -> new MenuSolicitante(api, entrada, usuario);
        };
        menu.executar();
        api.sair();
        Tela.info("Você saiu da conta.");
    }

    /** UC11: cadastro de beneficiário ou de instituição, com validação do documento. */
    private static void cadastrar(ClienteApi api, Entrada entrada, boolean instituicao) {
        Tela.titulo(instituicao ? "Cadastro de instituição parceira" : "Cadastro para receber equipamentos");
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("nome", entrada.texto(instituicao ? "Nome da instituição" : "Nome completo"));
        corpo.put("email", entrada.texto("E-mail"));
        corpo.put("telefone", entrada.textoOpcional("Telefone", null));
        corpo.put("endereco", entrada.texto("Endereço"));
        if (instituicao) {
            corpo.put("cnpj", entrada.texto("CNPJ"));
            corpo.put("razaoSocial", entrada.texto("Razão social"));
            corpo.put("responsavel", entrada.textoOpcional("Responsável", null));
        } else {
            corpo.put("cpf", entrada.texto("CPF"));
            corpo.put("dataNascimento", entrada.textoOpcional("Data de nascimento (AAAA-MM-DD)", null));
        }
        corpo.put("senha", entrada.texto("Crie uma senha"));
        Map<String, Object> u = api.postObjeto(instituicao ? "/cadastro/instituicao" : "/cadastro/beneficiario", corpo);
        switch (String.valueOf(u.get("situacaoCadastro"))) {
            case "VALIDADO" -> Tela.ok("Cadastro feito e documento validado! Já pode entrar e pedir equipamentos.");
            case "REJEITADO" -> Tela.erro("Cadastro feito, mas o documento foi recusado: " + u.get("motivoRejeicao")
                    + ". Procure a coordenação da ONG.");
            default -> Tela.info("Cadastro feito. A validação do documento está pendente; tente pedir mais tarde.");
        }
    }
}
