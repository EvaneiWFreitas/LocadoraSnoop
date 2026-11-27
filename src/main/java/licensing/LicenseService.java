package licensing;

import config.AppConfig;
import database.Database;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import security.Audit;
import security.Session;
import util.AppException;
import util.Crypto;
import util.Validation;

public final class LicenseService {
    public enum AlertLevel { NONE, WARN, HIGH, CRITICAL, EXPIRED }

    private final LicenseRepository repository = new LicenseRepository();
    private final LicenseServerClient remoteClient = new LicenseServerClient();

    public License get() {
        return repository.find();
    }

    public void initialize() {
        License license = get();
        if (license.hashIntegridade() == null || license.hashIntegridade().isBlank()) {
            String hash = computeHash(license);
            repository.save(withHash(license, hash));
            Audit.security("LICENCIAMENTO", "INTEGRIDADE_INICIADA", "Hash inicial da licença registrado.");
        }
        expireIfNeeded();
    }

    public String computeHash(License l) {
        String data = String.join("|",
                String.valueOf(l.id()), nullToEmpty(l.proprietario()), nullToEmpty(l.empresa()),
                nullToEmpty(l.codigo()), stamp(l.dataAtivacao()),
                l.dataVencimento() == null ? "" : l.dataVencimento().toString(),
                String.valueOf(l.diasContratados()), nullToEmpty(l.status()));
        return Crypto.hmacSha256(AppConfig.get("license.secret", "SnoopLocal2026!IntegrityKey"), data);
    }

    public boolean verifyIntegrity() {
        License l = get();
        boolean valid = Crypto.constantTimeEquals(computeHash(l), l.hashIntegridade());
        if (!valid) {
            Audit.security("LICENCIAMENTO", "ADULTERACAO_DETECTADA",
                    "Divergência entre os dados da licença e o hash de integridade.");
        }
        return valid;
    }

    public boolean isOperational() {
        License l = get();
        return "ATIVA".equals(l.status()) && l.dataVencimento() != null
                && !l.dataVencimento().isBefore(LocalDate.now()) && verifyIntegrity();
    }

    public long daysRemaining() {
        LocalDate expiry = get().dataVencimento();
        return expiry == null ? 0 : ChronoUnit.DAYS.between(LocalDate.now(), expiry);
    }

    public AlertLevel alertLevel() {
        License l = get();
        if (!"ATIVA".equals(l.status()) || l.dataVencimento() == null || l.dataVencimento().isBefore(LocalDate.now())) {
            return AlertLevel.EXPIRED;
        }
        long days = daysRemaining();
        if (days <= 1) return AlertLevel.CRITICAL;
        if (days <= 5) return AlertLevel.HIGH;
        if (days <= 10) return AlertLevel.WARN;
        return AlertLevel.NONE;
    }

    public String alertMessage() {
        return switch (alertLevel()) {
            case NONE -> "";
            case WARN -> "Atenção: sua licença vence em " + daysRemaining() + " dias.";
            case HIGH -> "AVISO: sua licença vence em " + daysRemaining() + " dias. Renove para não perder o acesso.";
            case CRITICAL -> "URGENTE: sua licença vence amanhã. Renove agora.";
            case EXPIRED -> "Licença vencida ou inativa. Somente o módulo de licenciamento está disponível.";
        };
    }

    public License activate(String owner, String company, int days, String notes) {
        Session.requireAdmin();
        String proprietario = Validation.text(owner, "o nome do proprietário", 180);
        String empresa = Validation.text(company, "o nome da empresa licenciada", 180);
        Validation.positive(days, "A quantidade de dias");
        if (days > 3650) {
            throw new AppException("O período máximo por ativação é 3650 dias.");
        }
        License current = get();
        LocalDateTime now = LocalDateTime.now();
        License candidate = new License(current.id(), proprietario, empresa, Crypto.licenseCode(), now,
                now.toLocalDate().plusDays(days), days, "ATIVA", Validation.optional(notes, 1000),
                null, now, Session.userId() > 0 ? Session.userId() : null);
        String hash = computeHash(candidate);
        License saved = withHash(candidate, hash);
        Database.transaction(c -> {
            repository.save(c, saved);
            repository.addHistory(c, history(current, saved, "ATIVACAO", days, notes, hash));
            return null;
        });
        backupSnapshot();
        Audit.security("LICENCIAMENTO", "ATIVACAO", "Licença ativada até " + saved.dataVencimento() + ".");
        return saved;
    }

    public License renew(int days, String notes) {
        Session.requireAdmin();
        if (!verifyIntegrity()) {
            throw new AppException("Integridade da licença comprometida. Renovação bloqueada por segurança.");
        }
        Validation.positive(days, "A quantidade de dias");
        if (days > 3650) {
            throw new AppException("O período máximo por renovação é 3650 dias.");
        }
        License current = get();
        LocalDate base = current.dataVencimento() != null && !current.dataVencimento().isBefore(LocalDate.now())
                ? current.dataVencimento() : LocalDate.now();
        LocalDate newExpiry = base.plusDays(days);
        License candidate = new License(current.id(), current.proprietario(), current.empresa(), current.codigo(),
                current.dataAtivacao(), newExpiry, current.diasContratados() + days, "ATIVA",
                Validation.optional(notes, 1000), null, LocalDateTime.now(),
                Session.userId() > 0 ? Session.userId() : null);
        String hash = computeHash(candidate);
        License saved = withHash(candidate, hash);
        Database.transaction(c -> {
            repository.save(c, saved);
            repository.addHistory(c, history(current, saved, "RENOVACAO", days, notes, hash));
            return null;
        });
        backupSnapshot();
        Audit.security("LICENCIAMENTO", "RENOVACAO",
                "Validade anterior=" + current.dataVencimento() + ", nova=" + newExpiry + ", dias=" + days);
        return saved;
    }

    public License updateMetadata(String owner, String company, String code, String notes, String status) {
        Session.requireAdmin();
        License current = get();
        if (!verifyIntegrity()) {
            throw new AppException("Integridade da licença comprometida. Alteração bloqueada por segurança.");
        }
        String proprietario = Validation.text(owner, "o nome do proprietário", 180);
        String empresa = Validation.text(company, "o nome da empresa", 180);
        String codigo = Validation.text(code, "o código da licença", 80);
        if (!List.of("ATIVA", "INATIVA", "SUSPENSA", "VENCIDA").contains(status)) {
            throw new AppException("Status de licença inválido.");
        }
        if ("ATIVA".equals(status) && current.dataVencimento() == null) {
            throw new AppException("Não é possível ativar sem data de vencimento. Use a ativação.");
        }
        License candidate = new License(current.id(), proprietario, empresa, codigo, current.dataAtivacao(),
                current.dataVencimento(), current.diasContratados(), status, Validation.optional(notes, 1000),
                null, LocalDateTime.now(), Session.userId() > 0 ? Session.userId() : null);
        String hash = computeHash(candidate);
        License saved = withHash(candidate, hash);
        Database.transaction(c -> {
            repository.save(c, saved);
            repository.addHistory(c, history(current, saved, "ALTERACAO_ADMIN", 0, notes, hash));
            return null;
        });
        backupSnapshot();
        Audit.security("LICENCIAMENTO", "ALTERACAO_ADMIN", "Dados cadastrais da licença alterados.");
        return saved;
    }

    public void expireIfNeeded() {
        License current = get();
        if ("ATIVA".equals(current.status()) && current.dataVencimento() != null
                && current.dataVencimento().isBefore(LocalDate.now())) {
            License candidate = new License(current.id(), current.proprietario(), current.empresa(), current.codigo(),
                    current.dataAtivacao(), current.dataVencimento(), current.diasContratados(), "VENCIDA",
                    current.observacoes(), current.hashIntegridade(), LocalDateTime.now(), current.atualizadoPor());
            String hash = computeHash(candidate);
            License saved = withHash(candidate, hash);
            Database.transaction(c -> {
                repository.save(c, saved);
                repository.addHistory(c, history(current, saved, "VENCIMENTO_AUTOMATICO", 0,
                        "Bloqueio automático por vencimento.", hash));
                return null;
            });
            backupSnapshot();
            Audit.warning("LICENCIAMENTO", "VENCIMENTO", "Licença vencida em " + current.dataVencimento() + ".");
        }
    }

    public List<LicenseHistory> history() {
        return repository.history();
    }

    public Optional<String> validateOnRemoteServer() {
        String code = get().codigo();
        if (code == null || code.isBlank() || "SNOOP-PENDENTE".equals(code)) {
            return Optional.empty();
        }
        return remoteClient.validate(code);
    }

    public Path backupSnapshot() {
        License l = get();
        StringBuilder json = new StringBuilder("{\n");
        json.append("  \"codigo\": \"").append(escape(l.codigo())).append("\",\n");
        json.append("  \"proprietario\": \"").append(escape(l.proprietario())).append("\",\n");
        json.append("  \"empresa\": \"").append(escape(l.empresa())).append("\",\n");
        json.append("  \"dataAtivacao\": \"").append(escape(String.valueOf(l.dataAtivacao()))).append("\",\n");
        json.append("  \"dataVencimento\": \"").append(escape(String.valueOf(l.dataVencimento()))).append("\",\n");
        json.append("  \"diasContratados\": ").append(l.diasContratados()).append(",\n");
        json.append("  \"status\": \"").append(escape(l.status())).append("\",\n");
        json.append("  \"hashIntegridade\": \"").append(escape(l.hashIntegridade())).append("\",\n");
        json.append("  \"copiadoEm\": \"").append(LocalDateTime.now()).append("\"\n}");
        Path file = AppConfig.path("storage/backups").resolve(
                "licenca_" + LocalDateTime.now().toString().replace(":", "-") + ".json");
        try {
            Files.writeString(file, json.toString(), StandardCharsets.UTF_8);
            return file;
        } catch (IOException e) {
            throw new AppException("Não foi possível gerar o backup da licença.", e);
        }
    }

    private LicenseHistory history(License before, License after, String action, int days, String notes, String hash) {
        return new LicenseHistory(0, after.id(), action, days, before.dataVencimento(), after.dataVencimento(),
                Session.userId() > 0 ? Session.userId() : null, LocalDateTime.now(),
                Validation.optional(notes, 1000), before.hashIntegridade(), hash);
    }

    private License withHash(License l, String hash) {
        return new License(l.id(), l.proprietario(), l.empresa(), l.codigo(), l.dataAtivacao(), l.dataVencimento(),
                l.diasContratados(), l.status(), l.observacoes(), hash, l.atualizadoEm(), l.atualizadoPor());
    }

    private String escape(String value) {
        return nullToEmpty(value).replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }

    private String stamp(LocalDateTime value) {
        return value == null ? "" : value.truncatedTo(ChronoUnit.SECONDS).toString();
    }
}
