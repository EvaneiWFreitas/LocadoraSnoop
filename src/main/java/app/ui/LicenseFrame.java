package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import licensing.License;
import model.Option;
import util.AppException;
import util.Format;

public final class LicenseFrame extends JFrame {
    private final SnoopController controller;
    private final JTextField owner = new JTextField(24);
    private final JTextField company = new JTextField(24);
    private final JTextField code = new JTextField(24);
    private final JTextField days = new JTextField(8);
    private final JTextField adminLogin = new JTextField(16);
    private final JPasswordField adminPass = new JPasswordField(16);
    private final JTextField observacoes = new JTextField(34);
    private final JComboBox<Option> status = new JComboBox<>();
    private final JLabel statusLabel = new JLabel("-");
    private final JLabel expiryLabel = new JLabel("-");
    private final JLabel remainingLabel = new JLabel("-");
    private final JLabel integrityLabel = new JLabel("-");
    private final JTable history = new JTable();

    public LicenseFrame(SnoopController controller) {
        this.controller = controller;
        setTitle("LOCADORA SNOOP - Licenciamento do sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(new Dimension(880, 680));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        add(header(), BorderLayout.NORTH);
        add(tabs(), BorderLayout.CENTER);
        refresh();
    }

    private JPanel header() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 8, 20));
        JLabel title = new JLabel("LICENCIAMENTO DO SISTEMA");
        title.setFont(title.getFont().deriveFont(Font.BOLD, 24f));
        panel.add(title, BorderLayout.WEST);
        JButton theme = Ui.button("Alternar tema", util.Theme::toggle);
        JPanel right = Ui.toolbar(theme);
        panel.add(right, BorderLayout.EAST);
        return panel;
    }

    private JTabbedPane tabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Licença", licensePanel());
        tabs.addTab("Histórico e segurança", securityPanel());
        return tabs;
    }

    private JPanel licensePanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(12, 20, 16, 20));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        int row = 0;
        row = addRow(panel, c, row, "Proprietário:", owner);
        row = addRow(panel, c, row, "Empresa licenciada:", company);
        row = addRow(panel, c, row, "Código da licença:", code);
        row = addRow(panel, c, row, "Status:", statusLabel);
        row = addRow(panel, c, row, "Vencimento:", expiryLabel);
        row = addRow(panel, c, row, "Dias restantes:", remainingLabel);
        row = addRow(panel, c, row, "Integridade:", integrityLabel);
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Dias para ativar/renovar:"), c);
        c.gridx = 1; panel.add(days, c);
        row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Observações:"), c);
        c.gridx = 1; panel.add(observacoes, c);
        row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Usuário administrador:"), c);
        c.gridx = 1; panel.add(adminLogin, c);
        row++;
        c.gridx = 0; c.gridy = row; panel.add(new JLabel("Senha do administrador:"), c);
        c.gridx = 1; panel.add(adminPass, c);
        row++;
        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        JPanel buttons = Ui.toolbar(
                Ui.button("ATIVAR LICENÇA", this::activate),
                Ui.button("RENOVAR LICENÇA", this::renew),
                Ui.button("SALVAR DADOS", this::save),
                Ui.button("GERAR BACKUP DA LICENÇA", this::backup),
                Ui.button("IR PARA LOGIN", this::goLogin),
                Ui.button("SAIR", () -> System.exit(0)));
        panel.add(buttons, c);
        return panel;
    }

    private JPanel securityPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 20, 20));
        panel.add(new JLabel("Histórico de ativações, renovações e alterações"), BorderLayout.NORTH);
        panel.add(new JScrollPane(history), BorderLayout.CENTER);
        return panel;
    }

    private int addRow(JPanel panel, GridBagConstraints c, int row, String label, java.awt.Component field) {
        c.gridx = 0; c.gridy = row; panel.add(new JLabel(label), c);
        c.gridx = 1; panel.add(field, c);
        return row + 1;
    }

    private void authenticate() {
        String user = adminLogin.getText().trim();
        String pass = new String(adminPass.getPassword());
        var logged = controller.login(user, pass);
        if (!"ADMINISTRADOR".equals(logged.perfil())) {
            controller.logout();
            throw new AppException("Somente o administrador pode alterar a licença.");
        }
    }

    private int daysValue() {
        try {
            return Integer.parseInt(days.getText().trim());
        } catch (Exception e) {
            throw new AppException("Informe a quantidade de dias em número inteiro.");
        }
    }

    private void activate() {
        authenticate();
        controller.ativarLicenca(owner.getText(), company.getText(), daysValue(), observacoes.getText());
        refresh();
        Ui.info(this, "Licença ativada com sucesso.");
        goLogin();
    }

    private void renew() {
        authenticate();
        controller.renovarLicenca(daysValue(), observacoes.getText());
        refresh();
        Ui.info(this, "Licença renovada com sucesso.");
        goLogin();
    }

    private void save() {
        authenticate();
        String selected = Ui.comboLabel(status).isEmpty() ? "INATIVA" : Ui.comboLabel(status);
        controller.alterarLicenca(owner.getText(), company.getText(), code.getText(), observacoes.getText(), selected);
        refresh();
        Ui.info(this, "Dados da licença salvos.");
    }

    private void backup() {
        authenticate();
        Path file = controller.backupLicenca();
        Ui.info(this, "Backup da licença: " + file.toAbsolutePath());
    }

    private void goLogin() {
        new LoginFrame(controller).setVisible(true);
        dispose();
    }

    private void refresh() {
        License license = controller.licenca();
        owner.setText(nullToEmpty(license.proprietario()));
        company.setText(nullToEmpty(license.empresa()));
        code.setText(nullToEmpty(license.codigo()));
        days.setText("30");
        statusLabel.setText(license.status());
        expiryLabel.setText(Format.date(license.dataVencimento()));
        long remaining = controller.diasRestantes();
        remainingLabel.setText("ATIVA".equals(license.status()) ? remaining + " dia(s)" : "0 dia(s)");
        integrityLabel.setText(controller.integridadeLicenca() ? "Íntegre" : "DIVERGENTE");
        status.removeAllItems();
        List.of("ATIVA", "INATIVA", "SUSPENSA", "VENCIDA").forEach(s -> status.addItem(new Option(0, s)));
        status.setSelectedItem(new Option(0, license.status()));
        Object[][] rows = controller.historicoLicenca().stream().map(h -> new Object[]{
                Format.dateTime(h.dataAcao()), h.acao(), h.diasAdicionais(), Format.date(h.validadeAnterior()),
                Format.date(h.validadeNova()), nullToEmpty(h.observacoes())}).toArray(Object[][]::new);
        Ui.setData(history, new String[]{"Data", "Ação", "Dias", "Validade anterior", "Nova validade", "Observações"},
                java.util.Arrays.asList(rows));
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
