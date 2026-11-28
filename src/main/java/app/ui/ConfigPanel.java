package app.ui;

import config.AppConfig;
import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.filechooser.FileNameExtensionFilter;
import model.ConfigEntry;
import util.Format;

public final class ConfigPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JTable table = new JTable();
    private final JTextField logoPath = new JTextField(34);

    public ConfigPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));
        logoPath.setText(controller.logoConfiguracao());
        add(Ui.header("Configurações", "Parâmetros gerais, aparência e logo do dashboard",
                Ui.button("Editar configuração", this::editar),
                Ui.button("Alternar tema", util.Theme::toggle),
                Ui.button("Atualizar", this::refresh)), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout(8, 8));
        center.add(logoBar(), BorderLayout.NORTH);
        center.add(Ui.card(new JScrollPane(table)), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);
        refresh();
    }

    private JPanel logoBar() {
        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        logo.add(new JLabel("Logo do dashboard:"));
        logo.add(logoPath);
        logo.add(Ui.button("Procurar...", this::procurarLogo));
        logo.add(Ui.button("Aplicar logo", this::aplicarLogo));
        logo.add(Ui.button("Remover logo", this::removerLogo));
        return logo;
    }

    @Override
    public void refresh() {
        Ui.setData(table, new String[]{"Chave", "Valor", "Descrição", "Atualizado em"},
                controller.configuracoes().stream().map(c -> new Object[]{c.chave(), c.valor(), c.descricao(),
                        Format.dateTime(c.atualizadoEm())}).toList());
    }

    private void editar() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Ui.error(this, "Selecione uma configuração.");
            return;
        }
        String key = String.valueOf(table.getValueAt(row, 0));
        ConfigEntry entry = controller.configuracoes().stream().filter(c -> c.chave().equals(key))
                .findFirst().orElseThrow();
        FormDialog dialog = new FormDialog(this, "Editar " + key, List.of(
                FormDialog.Field.text("valor", "Valor", entry.valor()),
                FormDialog.Field.text("descricao", "Descrição", entry.descricao())), v -> null);
        Map<String, Object> values = dialog.showForm();
        if (values != null) {
            controller.salvarConfiguracao(key, FormDialog.str(values, "valor"), FormDialog.str(values, "descricao"));
            if ("dashboard_logo".equals(key)) {
                logoPath.setText(FormDialog.str(values, "valor"));
            }
            refresh();
        }
    }

    private void procurarLogo() {
        JFileChooser chooser = new JFileChooser(AppConfig.path("storage/logo").toFile());
        chooser.setFileFilter(new FileNameExtensionFilter("Imagens (PNG, JPG, GIF, BMP)",
                "png", "jpg", "jpeg", "gif", "bmp"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            logoPath.setText(chooser.getSelectedFile().getAbsolutePath());
        }
    }

    private void aplicarLogo() {
        String salvo = controller.salvarLogoDashboard(logoPath.getText());
        logoPath.setText(salvo);
        refresh();
        Ui.info(this, salvo.isBlank() ? "Logo removido." : "Logo do dashboard atualizado.");
    }

    private void removerLogo() {
        logoPath.setText("");
        controller.salvarLogoDashboard("");
        refresh();
        Ui.info(this, "Logo removido.");
    }
}
