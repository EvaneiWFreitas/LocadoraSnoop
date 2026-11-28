package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import model.Option;
import util.Format;

public final class FinanceiroPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JSpinner inicio = dateSpinner(LocalDate.now().withDayOfMonth(1));
    private final JSpinner fim = dateSpinner(LocalDate.now());
    private final JTable pagamentos = new JTable();
    private final JTable multas = new JTable();
    private final JTable despesas = new JTable();
    private final JTable caixa = new JTable();
    private final JTable movimentacoes = new JTable();
    private final JTable locacoesPagas = new JTable();
    private final JLabel totalLocacoesPagas = new JLabel("Total: " + Format.money(BigDecimal.ZERO));

    public FinanceiroPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        add(Ui.toolbar(new JLabel(" De início:"), inicio, new JLabel(" até:"), fim,
                Ui.button("Atualizar", this::refresh)), BorderLayout.NORTH);
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Pagamentos", tablePanel(pagamentos));
        tabs.addTab("Multas", buttonsTable(multas, Ui.button("Pagar multa selecionada", this::pagarMulta)));
        tabs.addTab("Despesas", buttonsTable(despesas,
                Ui.button("Nova despesa", this::novaDespesa), Ui.button("Excluir despesa", this::excluirDespesa)));
        tabs.addTab("Caixa", buttonsTable(caixa, Ui.button("Abrir caixa", this::abrirCaixa),
                Ui.button("Fechar caixa", this::fecharCaixa)));
        tabs.addTab("Movimentações", tablePanel(movimentacoes));
        tabs.addTab("Locações devolvidas e pagas", summaryTable(locacoesPagas, totalLocacoesPagas));
        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    private JPanel tablePanel(JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel summaryTable(JTable table, JLabel total) {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        total.setFont(total.getFont().deriveFont(java.awt.Font.BOLD, 14f));
        panel.add(total, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buttonsTable(JTable table, javax.swing.JButton... buttons) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(Ui.toolbar(buttons), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private JSpinner dateSpinner(LocalDate date) {
        JSpinner spinner = new JSpinner(new SpinnerDateModel(java.util.Date.from(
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
        LocalDate a = period(inicio);
        LocalDate b = period(fim);
        Ui.setData(pagamentos, new String[]{"Cód.", "Data", "Cliente", "Tipo", "Forma", "Valor", "Comprovante"},
                controller.pagamentos(a, b));
        Ui.setData(multas, new String[]{"Cód.", "Cliente", "Locação", "Dias", "Valor", "Status", "Criação"},
                controller.multas("TODAS"));
        Ui.setData(despesas, new String[]{"Cód.", "Data", "Descrição", "Categoria", "Valor"},
                controller.despesas(a, b));
        Ui.setData(caixa, new String[]{"Cód.", "Abertura", "Fechamento", "Abertura R$", "Entradas", "Saídas",
                "Saldo", "Status"}, controller.caixas());
        Ui.setData(movimentacoes, new String[]{"Data", "Tipo", "Descrição", "Valor", "Origem"},
                controller.movimentacoes(a, b));
        List<Object[]> pagas = controller.locacoesDevolvidasPagas(a, b);
        Ui.setData(locacoesPagas, new String[]{"Cód.", "Cliente", "Devolução", "Valor total", "Desconto",
                "Valor pago", "Forma", "Comprovante"}, pagas);
        totalLocacoesPagas.setText("Total: " + Format.money(controller.totalLocacoesDevolvidasPagas(a, b))
                + " em " + pagas.size() + " locação(ões)");
    }

    private void pagarMulta() {
        int id = Ui.selectedId(multas);
        FormDialog dialog = new FormDialog(this, "Pagamento de multa #" + id, List.of(
                FormDialog.Field.combo("forma", "Forma de pagamento", paymentOptions(), "DINHEIRO")), v -> null);
        Map<String, Object> values = dialog.showForm();
        if (values != null) {
            controller.pagarMulta(id, FormDialog.str(values, "forma"));
            refresh();
        }
    }

    private void novaDespesa() {
        FormDialog dialog = new FormDialog(this, "Nova despesa", List.of(
                FormDialog.Field.text("descricao", "Descrição", ""),
                FormDialog.Field.text("categoria", "Categoria", ""),
                FormDialog.Field.decimal("valor", "Valor", 0),
                FormDialog.Field.date("data", "Data", LocalDate.now()),
                FormDialog.Field.area("obs", "Observações", "")), v -> null);
        Map<String, Object> values = dialog.showForm();
        if (values != null) {
            controller.registrarDespesa(FormDialog.str(values, "descricao"), FormDialog.str(values, "categoria"),
                    BigDecimal.valueOf(FormDialog.decimal(values, "valor")), FormDialog.date(values, "data"),
                    FormDialog.str(values, "obs"));
            refresh();
        }
    }

    private void excluirDespesa() {
        int id = Ui.selectedId(despesas);
        if (Ui.confirm(this, "Excluir despesa #" + id + "?")) {
            controller.excluirDespesa(id);
            refresh();
        }
    }

    private void abrirCaixa() {
        String value = Ui.input(this, "Valor inicial do caixa (ex.: 100.00):");
        if (value != null) {
            controller.abrirCaixa(BigDecimal.valueOf(Double.parseDouble(value.replace(",", "."))));
            refresh();
        }
    }

    private void fecharCaixa() {
        String obs = Ui.input(this, "Observações do fechamento (opcional):");
        controller.fecharCaixa(obs == null ? "" : obs);
        refresh();
    }

    private List<Option> paymentOptions() {
        return Arrays.asList("DINHEIRO", "PIX", "CARTAO", "BOLETO").stream()
                .map(s -> new Option(0, s)).toList();
    }
}
