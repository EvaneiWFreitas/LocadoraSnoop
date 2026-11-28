package app.ui;

import config.AppConfig;
import controller.SnoopController;
import java.awt.BorderLayout;
import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.JFileChooser;
import model.Option;
import model.ReportResult;
import util.Exporter;

public final class RelatoriosPanel extends JPanel implements Refreshable {
    private static final List<String[]> REPORTS = List.of(
            new String[]{"FILMES_CADASTRADOS", "Filmes cadastrados"},
            new String[]{"FILMES_DISPONIVEIS", "Filmes disponíveis"},
            new String[]{"FILMES_ALUGADOS", "Filmes alugados"},
            new String[]{"LOCACOES", "Locações por período"},
            new String[]{"DEVOLUCOES", "Devoluções"},
            new String[]{"ATRASOS", "Atrasos"},
            new String[]{"CLIENTES", "Clientes"},
            new String[]{"INADIMPLENCIA", "Inadimplência"},
            new String[]{"FATURAMENTO", "Faturamento"},
            new String[]{"DESPESAS", "Despesas"},
            new String[]{"MULTAS", "Multas"},
            new String[]{"MOVIMENTACOES", "Movimentações financeiras"},
            new String[]{"HISTORICO_FUNCIONARIOS", "Histórico de funcionários"});
    private final SnoopController controller;
    private final JComboBox<Option> tipo = new JComboBox<>();
    private final JSpinner inicio = dateSpinner(LocalDate.now().withDayOfMonth(1));
    private final JSpinner fim = dateSpinner(LocalDate.now());
    private final JTable table = new JTable();
    private ReportResult current;

    public RelatoriosPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        REPORTS.forEach(r -> tipo.addItem(new Option(0, r[1])));
        add(Ui.toolbar(new JLabel("Relatório:"), tipo, new JLabel(" De:"), inicio, new JLabel(" até:"), fim,
                Ui.button("Gerar", this::refresh),
                Ui.button("Exportar PDF", this::pdf),
                Ui.button("Exportar Excel", this::excel)), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    private JSpinner dateSpinner(LocalDate date) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(Date.from(
                date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant()), null, null,
                java.util.Calendar.DAY_OF_MONTH));
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        return spinner;
    }

    private LocalDate period(JSpinner spinner) {
        return ((Date) spinner.getValue()).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
    }

    @Override
    public void refresh() {
        String selected = Ui.comboLabel(tipo);
        String key = REPORTS.stream().filter(r -> r[1].equals(selected)).map(r -> r[0]).findFirst().orElse("CLIENTES");
        current = controller.relatorio(key, period(inicio), period(fim));
        Ui.setData(table, current.colunas().toArray(new String[0]), Ui.rows(current.linhas()));
    }

    private Path choose(String extension) {
        File initialDirectory = AppConfig.path("storage/backups").toFile();
        if (!initialDirectory.isDirectory()) {
            initialDirectory = AppConfig.home().toFile();
        }
        String defaultName = current.titulo().replaceAll("\\s+", "_") + extension;
        JFileChooser chooser = new JFileChooser(initialDirectory);
        chooser.setDialogTitle("Salvar relatório");
        chooser.setSelectedFile(new File(initialDirectory, defaultName));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION || chooser.getSelectedFile() == null) {
            return null;
        }
        return Exporter.destination(chooser.getSelectedFile(), chooser.getCurrentDirectory(), defaultName, extension);
    }

    private void pdf() {
        if (current == null) refresh();
        Path file = choose(".pdf");
        if (file != null) {
            Exporter.pdf(current, file);
            Ui.info(this, "PDF gerado: " + file.toAbsolutePath());
        }
    }

    private void excel() {
        if (current == null) refresh();
        Path file = choose(".xlsx");
        if (file != null) {
            Exporter.excel(current, file);
            Ui.info(this, "Excel gerado: " + file.toAbsolutePath());
        }
    }
}
