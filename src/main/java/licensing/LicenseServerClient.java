package licensing;

import config.AppConfig;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;
import security.Audit;

public final class LicenseServerClient {
    public Optional<String> validate(String code) {
        if (!AppConfig.getBoolean("license.remote.enabled", false)) {
            return Optional.empty();
        }
        String base = AppConfig.get("license.remote.url", "");
        if (base.isBlank()) {
            Audit.warning("LICENCIAMENTO", "SERVIDOR_REMOTO", "URL de validação remota não configurada.");
            return Optional.empty();
        }
        try {
            String url = base.endsWith("/") ? base : base + "/";
            URI uri = URI.create(url + "validate?code=" + URLEncoder.encode(code, StandardCharsets.UTF_8));
            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest request = HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10)).GET().build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() >= 200 && response.statusCode() < 300) {
                return Optional.ofNullable(response.body());
            }
            Audit.error("LICENCIAMENTO", "SERVIDOR_REMOTO", "HTTP " + response.statusCode());
        } catch (Exception e) {
            Audit.error("LICENCIAMENTO", "SERVIDOR_REMOTO", e.getMessage());
        }
        return Optional.empty();
    }
}
