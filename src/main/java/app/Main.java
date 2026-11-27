package app;

import app.ui.LicenseFrame;
import app.ui.LoginFrame;
import config.AppConfig;
import controller.SnoopController;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import util.Theme;

public final class Main {
    private Main() {
    }

    public static void main(String[] args) {
        System.setProperty("snoop.home", AppConfig.home().toString());
        Theme.install(AppConfig.get("app.theme", "dark"));
        SnoopController controller = new SnoopController();
        if (!controller.databaseAvailable()) {
            JOptionPane.showMessageDialog(null,
                    "Não foi possível conectar ao MySQL.\nVerifique se o XAMPP/MySQL está ativo e execute instalar.bat.",
                    "LOCADORA SNOOP", JOptionPane.ERROR_MESSAGE);
            return;
        }
        controller.startup();
        SwingUtilities.invokeLater(() -> {
            if (!controller.licencaAtiva()) {
                new LicenseFrame(controller).setVisible(true);
            } else {
                new LoginFrame(controller).setVisible(true);
            }
        });
    }
}
