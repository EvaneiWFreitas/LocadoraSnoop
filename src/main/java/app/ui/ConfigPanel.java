package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import model.ConfigEntry;
import util.Format;

public final class ConfigPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JTable table = new JTable();

    public ConfigPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        add(Ui.toolbar(Ui.button("Editar configuração", this::editar),
                Ui.button("Alternar tema", util.Theme::toggle),
                Ui.button("Atualizar", this::refresh)), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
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
            refresh();
        }
    }
}
