package br.infnet.doacoes.cli;

import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

/** Lê o que o usuário digita, repetindo a pergunta até a resposta ser válida. */
public class Entrada {
    private final Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    /** Com -Deco=true o programa repete o que foi lido (útil para gravar demonstrações). */
    private final boolean eco = Boolean.getBoolean("eco");

    public String texto(String pergunta) {
        while (true) {
            String v = linha(pergunta + ": ");
            if (!v.isBlank()) return v.trim();
            System.out.println("  Este campo é obrigatório.");
        }
    }

    /** Enter vazio devolve o valor padrão (ou null). */
    public String textoOpcional(String pergunta, String padrao) {
        String dica = padrao == null ? " (Enter para pular)" : " [" + padrao + "]";
        String v = linha(pergunta + dica + ": ").trim();
        return v.isEmpty() ? padrao : v;
    }

    public int inteiro(String pergunta, int min, int max) {
        while (true) {
            String v = linha(pergunta + ": ").trim();
            try {
                int n = Integer.parseInt(v);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignorado) {
                // cai na mensagem abaixo
            }
            System.out.printf("  Digite um número de %d a %d.%n", min, max);
        }
    }

    public int inteiro(String pergunta, int min, int max, int padrao) {
        while (true) {
            String v = linha(pergunta + " [" + padrao + "]: ").trim();
            if (v.isEmpty()) return padrao;
            try {
                int n = Integer.parseInt(v);
                if (n >= min && n <= max) return n;
            } catch (NumberFormatException ignorado) {
                // cai na mensagem abaixo
            }
            System.out.printf("  Digite um número de %d a %d.%n", min, max);
        }
    }

    public boolean simNao(String pergunta) {
        while (true) {
            String v = linha(pergunta + " (s/n): ").trim().toLowerCase();
            if (v.startsWith("s")) return true;
            if (v.startsWith("n")) return false;
            System.out.println("  Responda s ou n.");
        }
    }

    public LocalDate data(String pergunta, LocalDate padrao) {
        while (true) {
            String v = linha(pergunta + " (AAAA-MM-DD) [" + padrao + "]: ").trim();
            if (v.isEmpty()) return padrao;
            try {
                return LocalDate.parse(v);
            } catch (DateTimeParseException e) {
                System.out.println("  Data inválida. Exemplo: 2026-12-01");
            }
        }
    }

    /** Mostra as opções numeradas a partir de 1 e devolve o índice escolhido (0 = voltar). */
    public int escolher(String titulo, List<String> opcoes) {
        System.out.println(titulo);
        for (int i = 0; i < opcoes.size(); i++) System.out.printf("  %d) %s%n", i + 1, opcoes.get(i));
        System.out.println("  0) Voltar");
        return inteiro("Opção", 0, opcoes.size());
    }

    /** Menu da tela inicial (antes do login). */
    public int escolherInicial() {
        System.out.println();
        System.out.println("  1) Entrar");
        System.out.println("  2) Quero receber equipamentos (cadastro de beneficiário)");
        System.out.println("  3) Cadastrar uma instituição parceira");
        System.out.println("  0) Sair");
        return inteiro("Opção", 0, 3);
    }

    public void pausar() {
        linha("\n(Enter para continuar)");
    }

    private String linha(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            System.out.println("\nEntrada encerrada. Até logo!");
            System.exit(0);
        }
        String lido = scanner.nextLine();
        if (eco) System.out.println(lido);
        return lido;
    }
}
