package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import licensing.License;
import model.Option;
import util.Format;

public final class LicenciamentoPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JTextField owner = new JTextField(24);
    private final JTextField company = new JTextField(24);
    private final JTextField code = new JTextField(24);
    private final JTextField days = new JTextField(8);
    private final JTextField notes = new JTextField(34);
    private final javax.swing.JComboBox<Option> status = new javax.swing.JComboBox<>();
    private final JLabel details = new JLabel();
    private final JTable history = new JTable();

    public LicenciamentoPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Dados da licença"));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        int row = 0;
        row = addRow(form, c, row, "Proprietário:", owner);
        row = addRow(form, c, row, "Empresa licenciada:", company);
        row = addRow(form, c, row, "Código:", code);
        row = addRow(form, c, row, "Status:", status);
        row = addRow(form, c, row, "Dias para renovar/ativar:", days);
        row = addRow(form, c, row, "Observações:", notes);
        c.gridx = 0; c.gridy = row; c.gridwidth = 2; form.add(details, c);
        row++;
        c.gridx = 0; c.gridy = row; c.gridwidth = 2;
        form.add(Ui.toolbar(
                Ui.button("Ativar", this::ativar),
                Ui.button("Renovar licença", this::renovar),
                Ui.button("Salvar dados", this::salvar),
                Ui.button("Backup da licença", this::backup),
                Ui.button("Consultar servidor remoto", this::remoto)), c);
        add(form, BorderLayout.NORTH);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBorder(BorderFactory.createTitledBorder("Histórico de licenciamento"));
        bottom.add(new JScrollPane(history), BorderLayout.CENTER);
        add(bottom, BorderLayout.CENTER);
        refresh();
    }

    private int addRow(JPanel panel, GridBagConstraints c, int row, String label, java.awt.Component field) {
        c.gridx = 0; c.gridy = row; c.gridwidth = 1; panel.add(new JLabel(label), c);
        c.gridx = 1; panel.add(field, c);
        return row + 1;
    }

    @Override
    public void refresh() {
        License license = controller.licenca();
        owner.setText(nullToEmpty(license.proprietario()));
        company.setText(nullToEmpty(license.empresa()));
        code.setText(nullToEmpty(license.codigo()));
        days.setText("30");
        notes.setText(nullToEmpty(license.observacoes()));
        status.removeAllItems();
        List.of("ATIVA", "INATIVA", "SUSPENSA", "VENCIDA").forEach(s -> status.addItem(new Option(0, s)));
        status.setSelectedItem(new Option(0, license.status()));
        details.setText("<html>Vencimento: <b>" + Format.date(license.dataVencimento()) + "</b> | Dias restantes: "
                + controller.diasRestantes() + " | Integridade: "
                + (controller.integridadeLicenca() ? "Íntegre" : "DIVERGENTE") + "<br>"
                + controller.mensagemLicenca() + "</html>");
        Object[][] rows = controller.historicoLicenca().stream().map(h -> new Object[]{Format.dateTime(h.dataAcao()),
                h.acao(), h.diasAdicionais(), Format.date(h.validadeAnterior()), Format.date(h.validadeNova()),
                nullToEmpty(h.observacoes())}).toArray(Object[][]::new);
        Ui.setData(history, new String[]{"Data", "Ação", "Dias", "Validade anterior", "Nova validade", "Observações"},
                Arrays.asList(rows));
    }

    private int daysValue() {
        try {
            return Integer.parseInt(days.getText().trim());
        } catch (Exception e) {
            throw new util.AppException("Informe dias em número inteiro.");
        }
    }

    private void ativar() {
        controller.ativarLicenca(owner.getText(), company.getText(), daysValue(), notes.getText());
        refresh();
        Ui.info(this, "Licença ativada.");
    }

    private void renovar() {
        controller.renovarLicenca(daysValue(), notes.getText());
        refresh();
        Ui.info(this, "Licença renovada.");
    }

    private void salvar() {
        controller.alterarLicenca(owner.getText(), company.getText(), code.getText(), notes.getText(),
                Ui.comboLabel(status));
        refresh();
    }

    private void backup() {
        Path file = controller.backupLicenca();
        Ui.info(this, "Backup salvo em " + file.toAbsolutePath());
    }

    private void remoto() {
        var result = controller.validarRemotamente();
        Ui.info(this, result.orElse("Validação remota desativada ou indisponível (modo offline)."));
    }

    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
