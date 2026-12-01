package br.infnet.doacoes.model;

/** Ciclo do item declarado, da entrada até a catalogação ou o descarte. */
public enum StatusItemDoacao {
    AGUARDANDO_TRIAGEM, APROVADO, REPROVADO, CATALOGADO, DESCARTADO, NAO_RECEBIDO
}
