package service;

import config.AppConfig;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import model.ConfigEntry;
import repository.ConfigRepository;
import security.Audit;
import security.Session;
import util.AppException;
import util.Theme;

public final class ConfigService {
    private static final String LOGO_KEY = "dashboard_logo";
    private static final String LOGO_DESCRIPTION = "Logo exibido no dashboard";
    private static final String LOGO_DIR = "storage/logo";

    private final ConfigRepository repository = new ConfigRepository();

    public List<ConfigEntry> list() {
        return repository.list();
    }

    public String get(String chave, String fallback) {
        return repository.get(chave, fallback);
    }

    public String logo() {
        return get(LOGO_KEY, "");
    }

    public String salvarLogo(String origem) {
        if (origem == null || origem.isBlank()) {
            set(LOGO_KEY, "", LOGO_DESCRIPTION);
            return "";
        }
        Path source = Paths.get(origem.trim());
        if (!source.isAbsolute()) {
            source = AppConfig.home().resolve(source).normalize();
        }
        if (!Files.isRegularFile(source)) {
            throw new AppException("Arquivo de logo não encontrado: " + origem);
        }
        try {
            BufferedImage image = ImageIO.read(source.toFile());
            if (image == null) {
                throw new AppException("Formato de imagem não suportado.");
            }
        } catch (IOException e) {
            throw new AppException("Não foi possível ler a imagem: " + e.getMessage());
        }
        String relativo = LOGO_DIR + "/logo" + extension(source);
        Path destino = AppConfig.path(relativo);
        try {
            Files.copy(source, destino, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new AppException("Não foi possível salvar o logo: " + e.getMessage());
        }
        set(LOGO_KEY, relativo, LOGO_DESCRIPTION);
        return relativo;
    }

    public void set(String chave, String valor, String descricao) {
        repository.set(chave, valor, descricao, Session.userId());
        if ("tema".equals(chave)) {
            AppConfig.set("app.theme", valor);
            Theme.install(valor);
        }
        if ("multa_diaria".equals(chave)) {
            AppConfig.set("app.multa.diaria", valor);
        }
        if ("prazo_reserva_dias".equals(chave)) {
            AppConfig.set("app.reserva.prazo_dias", valor);
        }
        Audit.info("CONFIGURACOES", "ALTERACAO", chave + " = " + valor);
    }

    private String extension(Path source) {
        String nome = source.getFileName().toString().toLowerCase(Locale.ROOT);
        int indice = nome.lastIndexOf('.');
        String extensao = indice >= 0 ? nome.substring(indice) : "";
        return switch (extensao) {
            case ".png", ".jpg", ".jpeg", ".gif", ".bmp" -> extensao;
            default -> ".png";
        };
    }
}
