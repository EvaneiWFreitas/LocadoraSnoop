package service;

import config.AppConfig;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.BackupEntry;
import repository.BackupRepository;
import security.Audit;
import security.Session;
import util.AppException;

public final class BackupService {
    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private final BackupRepository repository = new BackupRepository();

    public Path backup() {
        Path dir = AppConfig.path(AppConfig.get("app.backup.dir", "storage/backups"));
        try {
            Files.createDirectories(dir);
        } catch (Exception e) {
            throw new AppException("Não foi possível criar o diretório de backup.", e);
        }
        Path file = dir.resolve("locadora_snoop_" + LocalDateTime.now().format(STAMP) + ".sql");
        Path defaults = credentialsFile(dir);
        try {
            List<String> command = new ArrayList<>();
            command.add(mysqlBin("mysqldump.exe"));
            command.add("--defaults-extra-file=" + defaults.toAbsolutePath());
            command.add("--single-transaction");
            command.add("--routines");
            command.add("--triggers");
            command.add("--default-character-set=utf8mb4");
            command.add("--databases");
            command.add("locadora_snoop");
            command.add("--result-file=" + file.toAbsolutePath());
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
            int code = process.waitFor();
            if (code != 0 || !Files.exists(file) || Files.size(file) == 0) {
                throw new AppException("Falha no mysqldump (código " + code + "): " + output.trim());
            }
            repository.register(Session.userId(), file.toAbsolutePath().toString(), "COMPLETO",
                    Files.size(file), "SUCESSO", "Backup gerado pelo módulo administrativo.");
            Audit.info("BACKUP", "BACKUP_CRIADO", "Backup: " + file.toAbsolutePath());
            return file;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AppException("Backup interrompido.", e);
        } catch (AppException e) {
            repository.register(Session.userId(), file.toString(), "COMPLETO", 0, "FALHA", e.getMessage());
            Audit.error("BACKUP", "BACKUP_FALHA", e.getMessage());
            throw e;
        } catch (Exception e) {
            repository.register(Session.userId(), file.toString(), "COMPLETO", 0, "FALHA", e.getMessage());
            Audit.error("BACKUP", "BACKUP_FALHA", e.getMessage());
            throw new AppException("Erro ao gerar backup: " + e.getMessage(), e);
        } finally {
            deleteQuietly(defaults);
        }
    }

    public void restore(Path file) {
        if (file == null || !Files.isRegularFile(file) || !file.toString().toLowerCase().endsWith(".sql")) {
            throw new AppException("Selecione um arquivo SQL de backup válido.");
        }
        Path defaults = credentialsFile(AppConfig.path("storage/backups"));
        try {
            List<String> command = new ArrayList<>();
            command.add(mysqlBin("mysql.exe"));
            command.add("--defaults-extra-file=" + defaults.toAbsolutePath());
            command.add("--default-character-set=utf8mb4");
            Process process = new ProcessBuilder(command).redirectErrorStream(true).start();
            try (OutputStream out = process.getOutputStream()) {
                out.write(Files.readAllBytes(file));
                out.flush();
            }
            String output;
            try (InputStream in = process.getInputStream()) {
                output = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            int code = process.waitFor();
            if (code != 0) {
                throw new AppException("Falha na restauração (código " + code + "): " + output.trim());
            }
            repository.register(Session.userId(), file.toAbsolutePath().toString(), "RESTAURACAO",
                    Files.size(file), "SUCESSO", "Backup restaurado.");
            Audit.warning("BACKUP", "RESTAURACAO", "Banco restaurado a partir de " + file.toAbsolutePath());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AppException("Restauração interrompida.", e);
        } catch (AppException e) {
            Audit.error("BACKUP", "RESTAURACAO_FALHA", e.getMessage());
            throw e;
        } catch (Exception e) {
            Audit.error("BACKUP", "RESTAURACAO_FALHA", e.getMessage());
            throw new AppException("Erro ao restaurar: " + e.getMessage(), e);
        } finally {
            deleteQuietly(defaults);
        }
    }

    public List<BackupEntry> history() {
        return repository.list();
    }

    public Path directory() {
        return AppConfig.path(AppConfig.get("app.backup.dir", "storage/backups"));
    }

    private Path credentialsFile(Path dir) {
        try {
            Files.createDirectories(dir);
            Path file = Files.createTempFile(dir, "snoop-client-", ".cnf");
            String content = "[client]\nuser=" + AppConfig.get("db.user", "root") + "\npassword="
                    + AppConfig.get("db.password", "") + "\n";
            Files.writeString(file, content, StandardCharsets.UTF_8);
            return file;
        } catch (Exception e) {
            throw new AppException("Não foi possível preparar credenciais do backup.", e);
        }
    }

    private String mysqlBin(String executable) {
        Path bin = Paths.get(AppConfig.get("db.mysql.bin", "C:/xampp/mysql/bin")).resolve(executable);
        return bin.toAbsolutePath().toString();
    }

    private void deleteQuietly(Path file) {
        try {
            Files.deleteIfExists(file);
        } catch (Exception ignored) {
        }
    }
}
