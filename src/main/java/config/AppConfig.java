package config;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public final class AppConfig {
    private static final Path HOME = resolveHome();
    private static final Path FILE = HOME.resolve("config").resolve("app.properties");
    private static final Properties PROPS = load();

    private AppConfig() {
    }

    private static Path resolveHome() {
        String explicit = System.getProperty("snoop.home");
        if (explicit != null && !explicit.isBlank()) {
            return Paths.get(explicit);
        }
        Path current = Paths.get("").toAbsolutePath();
        if (Files.exists(current.resolve("config").resolve("app.properties"))) {
            return current;
        }
        return Paths.get("C:/xampp/htdocs/LocadoraSnoop");
    }

    private static Properties load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                p.load(in);
            } catch (IOException e) {
                throw new IllegalStateException("Não foi possível carregar config/app.properties", e);
            }
        }
        return p;
    }

    public static Path home() {
        return HOME;
    }

    public static Path path(String relative) {
        Path p = HOME.resolve(relative);
        try {
            Files.createDirectories(p.getParent());
        } catch (IOException ignored) {
        }
        return p;
    }

    public static String get(String key, String fallback) {
        return PROPS.getProperty(key, fallback);
    }

    public static String get(String key) {
        return PROPS.getProperty(key, "");
    }

    public static int getInt(String key, int fallback) {
        try {
            return Integer.parseInt(get(key, String.valueOf(fallback)).trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static double getDouble(String key, double fallback) {
        try {
            return Double.parseDouble(get(key, String.valueOf(fallback)).trim().replace(",", "."));
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    public static boolean getBoolean(String key, boolean fallback) {
        return Boolean.parseBoolean(get(key, String.valueOf(fallback)).trim());
    }

    public static synchronized void set(String key, String value) {
        PROPS.setProperty(key, value);
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                PROPS.store(out, "LOCADORA SNOOP - configuração local");
            }
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível salvar config/app.properties", e);
        }
    }
}
