package br.infnet.doacoes.model;

/** Resposta do Serviço de Validação Cadastral (MR03 / UC11). */
public record ResultadoValidacao(boolean valido, String mensagem) {
    public static ResultadoValidacao ok() { return new ResultadoValidacao(true, "Documento válido."); }
    public static ResultadoValidacao invalido(String motivo) { return new ResultadoValidacao(false, motivo); }
}
