package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.nio.file.Path;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import util.Format;

public final class BackupPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JLabel directory = new JLabel();
    private final JTable table = new JTable();

    public BackupPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        directory.setBorder(BorderFactory.createEmptyBorder(6, 4, 6, 4));
        JPanel top = new JPanel(new BorderLayout());
        top.add(directory, BorderLayout.WEST);
        top.add(Ui.toolbar(
                Ui.button("Fazer backup agora", this::backup),
                Ui.button("Restaurar backup", this::restore),
                Ui.button("Abrir diretório", this::openDirectory),
                Ui.button("Atualizar", this::refresh)), BorderLayout.EAST);
        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        directory.setText("Diretório de backups: " + controller.diretorioBackups().toAbsolutePath());
        Ui.setData(table, new String[]{"Cód.", "Data", "Arquivo", "Tipo", "Tamanho (bytes)", "Status", "Obs."},
                controller.historicoBackups().stream().map(b -> new Object[]{b.id(), Format.dateTime(b.dataBackup()),
                        b.caminho(), b.tipo(), b.tamanhoBytes(), b.status(), b.observacoes()}).toList());
    }

    private void backup() {
        Path file = controller.fazerBackup();
        refresh();
        Ui.info(this, "Backup concluído:\n" + file.toAbsolutePath());
    }

    private void restore() {
        if (!Ui.confirm(this, "A restauração substitui dados atuais. Deseja continuar?")) {
            return;
        }
        JFileChooser chooser = new JFileChooser(controller.diretorioBackups().toFile());
        chooser.setDialogTitle("Selecione o backup SQL");
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            controller.restaurarBackup(chooser.getSelectedFile().toPath());
            refresh();
            Ui.info(this, "Backup restaurado com sucesso.");
        }
    }

    private void openDirectory() {
        try {
            java.awt.Desktop.getDesktop().open(controller.diretorioBackups().toFile());
        } catch (Exception e) {
            Ui.error(this, "Não foi possível abrir o diretório: " + e.getMessage());
        }
    }
}
