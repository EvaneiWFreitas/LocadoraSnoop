package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import util.Theme;

public final class LoginFrame extends JFrame {
    private static final int FIELD_HEIGHT = 44;
    private static final Color HERO_TOP = new Color(13, 71, 161);
    private static final Color HERO_BOTTOM = new Color(21, 101, 192);

    private final SnoopController controller;
    private final JTextField login = new JTextField();
    private final JPasswordField senha = new JPasswordField();

    public LoginFrame(SnoopController controller) {
        this.controller = controller;
        setTitle("LOCADORA SNOOP - Acesso ao sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);
        styleField(login);
        styleField(senha);
        setLayout(new BorderLayout());
        add(hero(), BorderLayout.WEST);
        add(form(), BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        SwingUtilities.invokeLater(login::requestFocusInWindow);
    }

    private JPanel hero() {
        JPanel panel = new GradientPanel();
        panel.setPreferredSize(new Dimension(340, 560));
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(48, 36, 36, 36));

        JLabel title = new JLabel("<html><font color='#FFFFFF'><b>LOCADORA<br>SNOOP</b></font></html>");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 34f));
        title.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(title);
        panel.add(Box.createVerticalStrut(14));

        JLabel subtitle = new JLabel("Gestão profissional de locação de vídeos");
        subtitle.setFont(subtitle.getFont().deriveFont(14f));
        subtitle.setForeground(new Color(225, 236, 250));
        subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(44));

        for (String feature : new String[]{
                "Filmes, gêneros e exemplares",
                "Locações, devoluções e reservas",
                "Financeiro, relatórios e auditoria",
                "Usuários, permissões e licenciamento"}) {
            JLabel item = new JLabel("•  " + feature);
            item.setFont(item.getFont().deriveFont(14f));
            item.setForeground(new Color(232, 241, 252));
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(item);
            panel.add(Box.createVerticalStrut(12));
        }

        panel.add(Box.createVerticalGlue());
        JLabel version = new JLabel("Versão 1.0.0");
        version.setFont(version.getFont().deriveFont(12f));
        version.setForeground(new Color(205, 222, 244));
        version.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(version);
        return panel;
    }

    private JPanel form() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBorder(BorderFactory.createEmptyBorder(32, 36, 32, 36));

        JPanel card = new JPanel(new GridBagLayout()) {
            @Override
            public void updateUI() {
                super.updateUI();
                setBackground(UIManager.getColor("Panel.background"));
            }
        };
        card.setBackground(UIManager.getColor("Panel.background"));
        Color border = UIManager.getColor("Component.borderColor");
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border == null ? new Color(210, 210, 210) : border),
                BorderFactory.createEmptyBorder(30, 32, 30, 32)));

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;

        int row = 0;
        JLabel heading = new JLabel("Acesso ao sistema");
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 24f));
        c.gridy = row++;
        c.insets = new Insets(0, 0, 4, 0);
        card.add(heading, c);

        JLabel help = new JLabel("Informe suas credenciais para continuar.");
        help.setFont(help.getFont().deriveFont(13f));
        help.setForeground(UIManager.getColor("Label.disabledForeground"));
        c.gridy = row++;
        c.insets = new Insets(0, 0, 18, 0);
        card.add(help, c);

        row = addField(card, c, row, "Usuário", login);
        row = addField(card, c, row, "Senha", senha);

        JButton entrar = Ui.button("ENTRAR", this::doLogin);
        entrar.setFont(entrar.getFont().deriveFont(Font.BOLD, 16f));
        styleButton(entrar);
        c.gridy = row++;
        c.insets = new Insets(22, 0, 0, 0);
        card.add(entrar, c);

        JButton theme = Ui.button("Alternar tema", Theme::toggle);
        theme.setFont(theme.getFont().deriveFont(13f));
        styleButton(theme);
        c.gridy = row++;
        c.insets = new Insets(8, 0, 0, 0);
        card.add(theme, c);

        String alert = controller.mensagemLicenca();
        if (!alert.isBlank()) {
            JTextArea warning = new JTextArea(alert);
            warning.setLineWrap(true);
            warning.setWrapStyleWord(true);
            warning.setEditable(false);
            warning.setFocusable(false);
            warning.setOpaque(false);
            warning.setFont(warning.getFont().deriveFont(12f));
            warning.setForeground(UIManager.getColor("Label.disabledForeground"));
            c.gridy = row++;
            c.insets = new Insets(16, 0, 0, 0);
            card.add(warning, c);
        }

        outer.add(card);
        getRootPane().setDefaultButton(entrar);
        return outer;
    }

    private int addField(JPanel panel, GridBagConstraints c, int row, String text, JTextField field) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 14f));
        c.gridy = row++;
        c.insets = new Insets(0, 0, 6, 0);
        panel.add(label, c);
        c.gridy = row++;
        c.insets = new Insets(0, 0, 12, 0);
        panel.add(field, c);
        return row;
    }

    private void styleField(JTextField field) {
        field.setFont(field.getFont().deriveFont(15f));
        field.setPreferredSize(new Dimension(320, FIELD_HEIGHT));
        field.setMinimumSize(new Dimension(200, FIELD_HEIGHT));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));
        field.setMargin(new Insets(10, 12, 10, 12));
    }

    private void styleButton(JButton button) {
        button.setPreferredSize(new Dimension(320, FIELD_HEIGHT));
        button.setMinimumSize(new Dimension(200, FIELD_HEIGHT));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, FIELD_HEIGHT));
    }

    private void doLogin() {
        controller.login(login.getText().trim(), new String(senha.getPassword()));
        if (!controller.licencaAtiva()) {
            controller.logout();
            new LicenseFrame(controller).setVisible(true);
            dispose();
            return;
        }
        new MainFrame(controller).setVisible(true);
        dispose();
    }

    private static final class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D graphics = (Graphics2D) g.create();
            graphics.setPaint(new GradientPaint(0, 0, HERO_TOP, 0, getHeight(), HERO_BOTTOM));
            graphics.fillRect(0, 0, getWidth(), getHeight());
            graphics.dispose();
        }
    }
}
