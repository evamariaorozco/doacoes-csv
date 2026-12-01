package br.infnet.doacoes.csv;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;

/** Prepara a pasta de dados: na primeira execução (ou com --reiniciar) copia os dados de exemplo. */
public final class PastaDados {
    public static final Path DADOS_INICIAIS = Path.of("dados-iniciais");

    private PastaDados() { }

    public static void preparar(Path pasta, boolean reiniciar) {
        try {
            if (!reiniciar && Files.exists(pasta.resolve("usuarios.csv"))) return;
            Files.createDirectories(pasta);
            try (Stream<Path> arquivos = Files.list(pasta)) {
                for (Path p : arquivos.filter(p -> p.toString().endsWith(".csv")).toList()) Files.delete(p);
            }
            try (Stream<Path> arquivos = Files.list(DADOS_INICIAIS)) {
                for (Path p : arquivos.toList()) {
                    Files.copy(p, pasta.resolve(p.getFileName()), StandardCopyOption.REPLACE_EXISTING);
                }
            }
        } catch (IOException e) {
            throw new UncheckedIOException("Não consegui preparar a pasta " + pasta + ". Rode o programa a partir da pasta do projeto.", e);
        }
    }
}
