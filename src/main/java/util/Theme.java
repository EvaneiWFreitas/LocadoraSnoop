package util;

import com.formdev.flatlaf.FlatDarkLaf;
import com.formdev.flatlaf.FlatLightLaf;
import config.AppConfig;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public final class Theme {
    private Theme() {
    }

    public static void install(String theme) {
        try {
            if ("light".equalsIgnoreCase(theme)) {
                UIManager.setLookAndFeel(new FlatLightLaf());
            } else {
                UIManager.setLookAndFeel(new FlatDarkLaf());
            }
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 8);
            UIManager.put("ScrollBar.thumbArc", 8);
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
        }
    }

    public static boolean isDark() {
        return !"light".equalsIgnoreCase(AppConfig.get("app.theme", "dark"));
    }

    public static void toggle() {
        String next = isDark() ? "light" : "dark";
        AppConfig.set("app.theme", next);
        install(next);
        for (java.awt.Window window : java.awt.Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(window);
            window.pack();
        }
    }

    public static String accent() {
        return isDark() ? "#4FC3F7" : "#1565C0";
    }
}
