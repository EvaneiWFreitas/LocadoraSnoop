package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.UIManager;
import security.Permission;
import util.Theme;

public final class MainFrame extends JFrame {
    private static final Color NAV_TOP = new Color(15, 42, 84);
    private static final Color NAV_BOTTOM = new Color(9, 27, 56);
    private static final Color NAV_TEXT = new Color(235, 242, 252);
    private static final Color NAV_MUTED = new Color(152, 176, 210);
    private static final Color NAV_ACCENT = new Color(79, 161, 236);

    private final SnoopController controller;
    private final JPanel content = new JPanel(new CardLayout());
    private final Map<String, JPanel> panels = new HashMap<>();
    private final Map<String, JButton> navButtons = new HashMap<>();
    private final JLabel moduleTitle = new JLabel("Visão geral");
    private final JLabel moduleHint = new JLabel("Indicadores e atalhos do sistema");
    private final JLabel licenseBadge = new JLabel();
    private String currentModule = "DASHBOARD";
    private final String[][] groups = {
            {"VISÃO GERAL", "DASHBOARD"},
            {"OPERAÇÃO", "FILMES", "CLIENTES", "LOCACOES", "DEVOLUCOES", "RESERVAS"},
            {"GESTÃO", "FINANCEIRO", "RELATORIOS"},
            {"ADMINISTRAÇÃO", "USUARIOS", "LICENCIAMENTO", "BACKUP", "CONFIGURACOES", "LOGS"}
    };

    public MainFrame(SnoopController controller) {
        this.controller = controller;
        setTitle("LOCADORA SNOOP - Painel administrativo");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(new Dimension(1360, 840));
        setMinimumSize(new Dimension(1120, 700));
        setLocationRelativeTo(null);

        JPanel shell = new JPanel(new BorderLayout());
        shell.add(topBar(), BorderLayout.NORTH);
        shell.add(content, BorderLayout.CENTER);
        shell.add(bottomBar(), BorderLayout.SOUTH);
        add(navigation(), BorderLayout.WEST);
        add(shell, BorderLayout.CENTER);

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (Ui.confirm(MainFrame.this, "Deseja sair do sistema?")) {
                    controller.logout();
                    dispose();
                    System.exit(0);
                }
            }
        });
        showModule("DASHBOARD");
        Timer timer = new Timer(60000, e -> updateLicenseBadge());
        timer.setRepeats(true);
        timer.start();
        updateLicenseBadge();
    }

    private JPanel navigation() {
        JPanel panel = new GradientPanel();
        panel.setPreferredSize(new Dimension(238, 0));
        panel.setLayout(new BorderLayout());
        panel.add(brandBlock(), BorderLayout.NORTH);

        JPanel menu = new JPanel(new GridBagLayout());
        menu.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        int row = 0;
        for (String[] group : groups) {
            JLabel heading = new JLabel(group[0]);
            heading.setFont(heading.getFont().deriveFont(Font.BOLD, 11f));
            heading.setForeground(NAV_MUTED);
            c.gridy = row++;
            c.insets = new Insets(8, 18, 4, 18);
            menu.add(heading, c);
            for (int i = 1; i < group.length; i++) {
                String module = group[i];
                JButton button = navButton(module);
                navButtons.put(module, button);
                c.gridy = row++;
                c.insets = new Insets(0, 10, 4, 10);
                menu.add(button, c);
            }
        }
        c.gridy = row++;
        c.weighty = 1;
        c.fill = GridBagConstraints.NONE;
        menu.add(Box.createVerticalGlue(), c);
        panel.add(menu, BorderLayout.CENTER);
        panel.add(sidebarFooter(), BorderLayout.SOUTH);
        return panel;
    }

    private JPanel brandBlock() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(24, 18, 16, 18));
        JLabel mark = new JLabel("LS", SwingConstants.CENTER);
        mark.setFont(mark.getFont().deriveFont(Font.BOLD, 18f));
        mark.setForeground(Color.WHITE);
        mark.setBackground(NAV_ACCENT);
        mark.setOpaque(true);
        mark.setBorder(BorderFactory.createLineBorder(new Color(255, 255, 255, 70), 1, true));
        mark.setPreferredSize(new Dimension(46, 46));

        JPanel text = new JPanel();
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.setOpaque(false);
        JLabel brand = new JLabel("LOCADORA SNOOP");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 15f));
        brand.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Painel administrativo");
        subtitle.setFont(subtitle.getFont().deriveFont(11f));
        subtitle.setForeground(NAV_MUTED);
        text.add(brand);
        text.add(Box.createVerticalStrut(2));
        text.add(subtitle);
        panel.add(mark);
        panel.add(text);
        return panel;
    }

    private JButton navButton(String module) {
        JButton button = new JButton(Permission.valueOf(module).label());
        boolean allowed = controller.hasPermission(module);
        button.setEnabled(allowed);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setOpaque(false);
        button.setFont(button.getFont().deriveFont(Font.PLAIN, 13f));
        button.setForeground(allowed ? NAV_TEXT : NAV_MUTED);
        button.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        button.addActionListener(e -> showModule(module));
        return button;
    }

    private JPanel sidebarFooter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(255, 255, 255, 35), 1, true),
                BorderFactory.createEmptyBorder(12, 18, 16, 18)));
        JLabel user = new JLabel("Usuário: " + controller.currentUser().nome());
        user.setFont(user.getFont().deriveFont(Font.BOLD, 12f));
        user.setForeground(NAV_TEXT);
        JLabel profile = new JLabel(controller.currentUser().perfil());
        profile.setFont(profile.getFont().deriveFont(11f));
        profile.setForeground(NAV_MUTED);
        panel.add(user, BorderLayout.NORTH);
        panel.add(profile, BorderLayout.CENTER);
        return panel;
    }

    private JPanel topBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(14, 24, 12, 24));
        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        moduleTitle.setFont(moduleTitle.getFont().deriveFont(Font.BOLD, 22f));
        moduleHint.setFont(moduleHint.getFont().deriveFont(12f));
        moduleHint.setForeground(UIManager.getColor("Label.disabledForeground"));
        titles.add(moduleTitle);
        titles.add(Box.createVerticalStrut(2));
        titles.add(moduleHint);
        panel.add(titles, BorderLayout.WEST);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(licenseBadge);
        JLabel user = new JLabel("Olá, " + controller.currentUser().nome());
        user.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Ui.borderColor(), 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        right.add(user);
        right.add(Ui.button("Tema", Theme::toggle));
        right.add(Ui.button("Sair", () -> {
            if (Ui.confirm(this, "Deseja encerrar a sessão?")) {
                controller.logout();
                dispose();
                new LoginFrame(controller).setVisible(true);
            }
        }));
        panel.add(right, BorderLayout.EAST);
        return panel;
    }

    private JPanel bottomBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Ui.borderColor()),
                BorderFactory.createEmptyBorder(6, 24, 8, 24)));
        JLabel message = new JLabel(controller.mensagemLicenca());
        message.setFont(message.getFont().deriveFont(12f));
        message.setForeground(new Color(200, 130, 20));
        JLabel version = new JLabel("Locadora Snoop v1.0.0");
        version.setFont(version.getFont().deriveFont(11f));
        version.setForeground(UIManager.getColor("Label.disabledForeground"));
        panel.add(message, BorderLayout.WEST);
        panel.add(version, BorderLayout.EAST);
        return panel;
    }

    private void updateLicenseBadge() {
        boolean active = controller.licencaAtiva();
        String text = active
                ? "Licença ativa - vence " + controller.licenca().dataVencimento()
                : "LICENÇA BLOQUEANTE";
        licenseBadge.setText(text);
        licenseBadge.setFont(licenseBadge.getFont().deriveFont(Font.BOLD, 12f));
        licenseBadge.setOpaque(true);
        licenseBadge.setBackground(active ? new Color(40, 160, 90, 30) : new Color(220, 60, 60, 35));
        licenseBadge.setForeground(active ? new Color(35, 140, 80) : Color.RED);
        licenseBadge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(licenseBadge.getForeground(), 1, true),
                BorderFactory.createEmptyBorder(6, 12, 6, 12)));
        if (!active) {
            Ui.error(this, controller.mensagemLicenca() + "\nAcesso aos módulos operacionais foi bloqueado.");
            dispose();
            new LicenseFrame(controller).setVisible(true);
        }
    }

    private void showModule(String module) {
        try {
            controller.require(module);
        } catch (Exception e) {
            Ui.error(this, e.getMessage());
            return;
        }
        JPanel panel = panels.computeIfAbsent(module, this::createPanel);
        if (content.getComponentCount() == 0 || panel.getParent() != content) {
            content.add(panel, module);
        }
        CardLayout layout = (CardLayout) content.getLayout();
        layout.show(content, module);
        if (panel instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
        currentModule = module;
        moduleTitle.setText(Permission.valueOf(module).label());
        moduleHint.setText(hint(module));
        navButtons.forEach((key, button) -> {
            boolean selected = key.equals(currentModule);
            button.setOpaque(selected);
            button.setBackground(selected ? new Color(255, 255, 255, 38) : NAV_TOP);
            button.setForeground(selected ? NAV_ACCENT : (button.isEnabled() ? NAV_TEXT : NAV_MUTED));
            button.setFont(button.getFont().deriveFont(selected ? Font.BOLD : Font.PLAIN, 13f));
        });
    }

    private String hint(String module) {
        return switch (module) {
            case "DASHBOARD" -> "Indicadores e atalhos do sistema";
            case "FILMES", "CLIENTES", "LOCACOES", "DEVOLUCOES", "RESERVAS" -> "Operação do dia a dia da locadora";
            case "FINANCEIRO", "RELATORIOS" -> "Entradas, saídas e análises do negócio";
            case "USUARIOS" -> "Contas, perfis e permissões de acesso";
            case "LICENCIAMENTO", "BACKUP" -> "Segurança, continuidade e integridade dos dados";
            case "CONFIGURACOES", "LOGS" -> "Parâmetros e auditoria do sistema";
            default -> "Módulo do sistema";
        };
    }

    private JPanel createPanel(String module) {
        return switch (module) {
            case "DASHBOARD" -> new DashboardPanel(controller);
            case "FILMES" -> new FilmesPanel(controller);
            case "CLIENTES" -> new ClientesPanel(controller);
            case "LOCACOES" -> new LocacoesPanel(controller);
            case "DEVOLUCOES" -> new DevolucoesPanel(controller);
            case "RESERVAS" -> new ReservasPanel(controller);
            case "FINANCEIRO" -> new FinanceiroPanel(controller);
            case "USUARIOS" -> new UsuariosPanel(controller);
            case "RELATORIOS" -> new RelatoriosPanel(controller);
            case "LICENCIAMENTO" -> new LicenciamentoPanel(controller);
            case "BACKUP" -> new BackupPanel(controller);
            case "CONFIGURACOES" -> new ConfigPanel(controller);
            case "LOGS" -> new LogsPanel(controller);
            default -> new JPanel();
        };
    }

    private static final class GradientPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D graphics = (Graphics2D) g.create();
            graphics.setPaint(new GradientPaint(0, 0, NAV_TOP, 0, getHeight(), NAV_BOTTOM));
            graphics.fillRect(0, 0, getWidth(), getHeight());
            graphics.dispose();
        }
    }
}
