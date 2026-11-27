package security;

import config.AppConfig;
import database.Database;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;

public final class Audit {
    private Audit() {
    }

    public static void info(String modulo, String acao, String detalhes) {
        log(modulo, acao, detalhes, "INFO");
    }

    public static void warning(String modulo, String acao, String detalhes) {
        log(modulo, acao, detalhes, "AVISO");
    }

    public static void error(String modulo, String acao, String detalhes) {
        log(modulo, acao, detalhes, "ERRO");
    }

    public static void security(String modulo, String acao, String detalhes) {
        log(modulo, acao, detalhes, "SEGURANCA");
    }

    public static void log(String modulo, String acao, String detalhes, String nivel) {
        String safeDetails = detalhes == null ? "" : detalhes.substring(0, Math.min(detalhes.length(), 4000));
        try {
            Database.update("INSERT INTO logs_sistema (usuario_id, acao, modulo, detalhes, nivel, data_acao) "
                            + "VALUES (?,?,?,?,?,?)",
                    Session.userId() > 0 ? Session.userId() : null, acao, modulo, safeDetails, nivel,
                    LocalDateTime.now());
        } catch (Exception ignored) {
        }
        try {
            String line = LocalDateTime.now() + " [" + nivel + "] " + modulo + " | " + acao + " | " + safeDetails + System.lineSeparator();
            Files.writeString(AppConfig.path("logs/sistema.log"), line, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}
