package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import model.Cliente;
import model.Filme;
import model.Option;

public final class ReservasPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JComboBox<Option> filtro = new JComboBox<>();
    private final JTable table = new JTable();

    public ReservasPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        filtro.addItem(new Option(0, "TODAS"));
        Arrays.asList("PENDENTE", "CONFIRMADA", "RETIRADA", "CANCELADA", "EXPIRADA")
                .forEach(s -> filtro.addItem(new Option(0, s)));
        add(Ui.toolbar(new JLabel("Status:"), filtro,
                Ui.button("Pesquisar", this::refresh),
                Ui.button("Nova reserva", this::nova),
                Ui.button("Confirmar", this::confirmar),
                Ui.button("Retirar", this::retirar),
                Ui.button("Cancelar", this::cancelar),
                Ui.button("Atualizar", this::refresh)), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        Ui.setData(table, new String[]{"Cód.", "Cliente", "Filme", "Reserva", "Retirada", "Status"},
                controller.reservas(Ui.comboLabel(filtro)));
    }

    private List<Option> clientes() {
        return controller.clientes("").stream()
                .map(c -> new Option(c.id(), c.nome() + " - " + c.cpf())).toList();
    }

    private List<Option> filmes() {
        return controller.filmes("", 0, 0, true).stream()
                .map(f -> new Option(f.id(), f.titulo())).toList();
    }

    private void nova() {
        FormDialog dialog = new FormDialog(this, "Nova reserva", List.of(
                FormDialog.Field.combo("cliente", "Cliente", clientes(), null),
                FormDialog.Field.combo("filme", "Filme", filmes(), null),
                FormDialog.Field.date("retirada", "Data de retirada", LocalDate.now().plusDays(2)),
                FormDialog.Field.area("obs", "Observações", "")), v -> null);
        Map<String, Object> values = dialog.showForm();
        if (values != null) {
            long id = controller.reservar(FormDialog.id(values, "cliente"), FormDialog.id(values, "filme"),
                    FormDialog.date(values, "retirada"), FormDialog.str(values, "obs"));
            refresh();
            Ui.info(this, "Reserva #" + id + " registrada.");
        }
    }

    private void confirmar() {
        int id = Ui.selectedId(table);
        controller.confirmarReserva(id);
        refresh();
    }

    private void retirar() {
        int id = Ui.selectedId(table);
        FormDialog dialog = new FormDialog(this, "Retirada da reserva #" + id, List.of(
                FormDialog.Field.integer("dias", "Dias de locação", 3),
                FormDialog.Field.combo("forma", "Forma de pagamento", paymentOptions(), "DINHEIRO"),
                FormDialog.Field.check("pagar", "Pagar agora", true)), v -> null);
        Map<String, Object> values = dialog.showForm();
        if (values != null) {
            long locacao = controller.retirarReserva(id, FormDialog.id(values, "dias"),
                    FormDialog.str(values, "forma"), FormDialog.bool(values, "pagar"));
            refresh();
            Ui.info(this, "Reserva retirada. Locação #" + locacao + " criada.");
        }
    }

    private List<Option> paymentOptions() {
        return Arrays.asList("DINHEIRO", "PIX", "CARTAO", "BOLETO").stream()
                .map(s -> new Option(0, s)).toList();
    }

    private void cancelar() {
        int id = Ui.selectedId(table);
        if (Ui.confirm(this, "Confirma o cancelamento da reserva #" + id + "?")) {
            controller.cancelarReserva(id);
            refresh();
        }
    }
}
