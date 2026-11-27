package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import util.Theme;

public final class LoginFrame extends JFrame {
    private static final int FIELD_WIDTH = 280;
    private static final int BUTTON_WIDTH = 360;
    private static final int FIELD_HEIGHT = 44;

    private final SnoopController controller;
    private final JTextField login = new JTextField(28);
    private final JPasswordField senha = new JPasswordField(28);

    public LoginFrame(SnoopController controller) {
        this.controller = controller;
        setTitle("LOCADORA SNOOP - Acesso ao sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(new Dimension(640, 480));
        setLocationRelativeTo(null);
        setResizable(false);
        styleField(login);
        styleField(senha);
        setLayout(new BorderLayout());
        add(brand(), BorderLayout.NORTH);
        add(form(), BorderLayout.CENTER);
    }

    private JPanel brand() {
        JPanel panel = new JPanel();
        panel.setBorder(BorderFactory.createEmptyBorder(28, 20, 12, 20));
        JLabel title = new JLabel("LOCADORA SNOOP");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 30f));
        JLabel subtitle = new JLabel("Gestão profissional de locação de vídeos");
        subtitle.setFont(subtitle.getFont().deriveFont(13f));
        panel.add(title);
        panel.add(subtitle);
        return panel;
    }

    private void styleField(javax.swing.JTextField field) {
        Dimension size = new Dimension(FIELD_WIDTH, FIELD_HEIGHT);
        field.setFont(field.getFont().deriveFont(16f));
        field.setPreferredSize(size);
        field.setMinimumSize(size);
        field.setMaximumSize(size);
        field.setMargin(new Insets(8, 12, 8, 12));
    }

    private void styleButton(JButton button) {
        Dimension size = new Dimension(BUTTON_WIDTH, FIELD_HEIGHT);
        button.setPreferredSize(size);
        button.setMinimumSize(size);
        button.setMaximumSize(size);
    }

    private JPanel form() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(18, 56, 34, 56));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 6, 10, 6);
        c.gridx = 0;
        c.gridy = 0;
        JLabel loginLabel = new JLabel("Usuário");
        loginLabel.setFont(loginLabel.getFont().deriveFont(Font.BOLD, 15f));
        panel.add(loginLabel, c);
        c.gridx = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        panel.add(login, c);
        c.gridx = 0;
        c.gridy = 1;
        JLabel senhaLabel = new JLabel("Senha");
        senhaLabel.setFont(senhaLabel.getFont().deriveFont(Font.BOLD, 15f));
        panel.add(senhaLabel, c);
        c.gridx = 1;
        c.weightx = 0;
        c.fill = GridBagConstraints.NONE;
        panel.add(senha, c);
        c.gridx = 1;
        c.gridy = 2;
        c.gridwidth = 1;
        c.fill = GridBagConstraints.NONE;
        c.anchor = GridBagConstraints.CENTER;
        JButton entrar = Ui.button("ENTRAR", this::doLogin);
        entrar.setFont(entrar.getFont().deriveFont(Font.BOLD, 16f));
        styleButton(entrar);
        panel.add(entrar, c);
        c.gridy = 3;
        JButton theme = Ui.button("Alternar tema claro/escuro", Theme::toggle);
        theme.setFont(theme.getFont().deriveFont(14f));
        styleButton(theme);
        panel.add(theme, c);
        String alert = controller.mensagemLicenca();
        if (!alert.isBlank()) {
            c.gridx = 1;
            c.gridy = 4;
            JLabel warning = new JLabel("<html><b>" + alert + "</b></html>");
            warning.setForeground(java.awt.Color.ORANGE.darker());
            panel.add(warning, c);
        }
        getRootPane().setDefaultButton(entrar);
        return panel;
    }

    private void doLogin() {
        controller.login(login.getText(), new String(senha.getPassword()));
        if (!controller.licencaAtiva()) {
            controller.logout();
            new LicenseFrame(controller).setVisible(true);
            dispose();
            return;
        }
        new MainFrame(controller).setVisible(true);
        dispose();
    }
}
