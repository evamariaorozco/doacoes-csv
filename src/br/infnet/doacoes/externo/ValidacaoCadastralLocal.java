package br.infnet.doacoes.externo;

import br.infnet.doacoes.model.ResultadoValidacao;
import br.infnet.doacoes.model.TipoPessoa;

/**
 * Substituto local do serviço externo: confere os dígitos verificadores do CPF e do CNPJ.
 * Na integração real, esta classe dá lugar a um cliente HTTP do serviço contratado pela ONG.
 */
public class ValidacaoCadastralLocal implements ServicoValidacaoCadastral {
    private boolean indisponivel;

    public void simularIndisponibilidade(boolean valor) { this.indisponivel = valor; }

    @Override
    public ResultadoValidacao validar(String documento, TipoPessoa tipo) {
        if (indisponivel) throw new ServicoIndisponivelException("Serviço de Validação Cadastral fora do ar.");
        String numeros = documento == null ? "" : documento.replaceAll("\\D", "");
        boolean ok = tipo == TipoPessoa.FISICA ? cpfValido(numeros) : cnpjValido(numeros);
        return ok ? ResultadoValidacao.ok()
                : ResultadoValidacao.invalido((tipo == TipoPessoa.FISICA ? "CPF" : "CNPJ") + " inválido: " + documento);
    }

    static boolean cpfValido(String c) {
        if (c.length() != 11 || c.chars().distinct().count() == 1) return false;
        return digito(c, 9, 10) == c.charAt(9) - '0' && digito(c, 10, 11) == c.charAt(10) - '0';
    }

    private static int digito(String c, int tamanho, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < tamanho; i++) soma += (c.charAt(i) - '0') * (pesoInicial - i);
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }

    static boolean cnpjValido(String c) {
        if (c.length() != 14 || c.chars().distinct().count() == 1) return false;
        int[] p1 = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        int[] p2 = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
        return digitoCnpj(c, p1) == c.charAt(12) - '0' && digitoCnpj(c, p2) == c.charAt(13) - '0';
    }

    private static int digitoCnpj(String c, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) soma += (c.charAt(i) - '0') * pesos[i];
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
