package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.Timer;
import security.Permission;
import util.Theme;

public final class MainFrame extends JFrame {
    private final SnoopController controller;
    private final JPanel content = new JPanel(new CardLayout());
    private final Map<String, JPanel> panels = new HashMap<>();
    private final JLabel licenseBadge = new JLabel();
    private final String[] modules = {"DASHBOARD", "FILMES", "CLIENTES", "LOCACOES", "DEVOLUCOES", "RESERVAS",
            "FINANCEIRO", "USUARIOS", "RELATORIOS", "LICENCIAMENTO", "BACKUP", "CONFIGURACOES", "LOGS"};

    public MainFrame(SnoopController controller) {
        this.controller = controller;
        setTitle("LOCADORA SNOOP - Painel administrativo");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setSize(new Dimension(1280, 800));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(sidebar(), BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        add(topBar(), BorderLayout.NORTH);
        add(bottomBar(), BorderLayout.SOUTH);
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

    private JPanel sidebar() {
        JPanel panel = new JPanel();
        panel.setPreferredSize(new Dimension(220, 800));
        panel.setLayout(new GridLayout(modules.length + 2, 1, 4, 4));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        JLabel brand = new JLabel("LOCADORA SNOOP");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 16f));
        brand.setBorder(BorderFactory.createEmptyBorder(8, 8, 12, 8));
        panel.add(brand);
        for (String module : modules) {
            JButton button = new JButton(Permission.valueOf(module).label());
            button.setEnabled(controller.hasPermission(module));
            button.setHorizontalAlignment(javax.swing.SwingConstants.LEFT);
            button.addActionListener(e -> showModule(module));
            panel.add(button);
        }
        return panel;
    }

    private JPanel topBar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));
        JLabel app = new JLabel("Painel administrativo");
        app.setFont(app.getFont().deriveFont(Font.BOLD, 18f));
        panel.add(app, BorderLayout.WEST);
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.add(licenseBadge);
        right.add(new JLabel("Usuário: " + controller.currentUser().nome()));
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
        panel.setBorder(BorderFactory.createEmptyBorder(4, 16, 10, 16));
        JLabel message = new JLabel(controller.mensagemLicenca());
        message.setForeground(new Color(220, 140, 20));
        panel.add(message, BorderLayout.WEST);
        return panel;
    }

    private void updateLicenseBadge() {
        String text = controller.licencaAtiva()
                ? "Licença ativa - vence " + controller.licenca().dataVencimento()
                : "LICENÇA BLOQUEANTE: " + controller.mensagemLicenca();
        licenseBadge.setText(text);
        licenseBadge.setForeground(controller.licencaAtiva() ? new Color(40, 160, 90) : Color.RED);
        if (!controller.licencaAtiva()) {
            Ui.error(this, controller.mensagemLicenca() + "\nAcesso aos módulos operacionais foi bloqueado.");
            dispose();
            new app.ui.LicenseFrame(controller).setVisible(true);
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
        content.add(panel, module);
        CardLayout layout = (CardLayout) content.getLayout();
        layout.show(content, module);
        if (panel instanceof Refreshable refreshable) {
            refreshable.refresh();
        }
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
}
