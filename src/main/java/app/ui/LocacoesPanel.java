package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import model.Cliente;
import model.Filme;
import model.Option;
import util.Format;

public final class LocacoesPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JTextField filtro = new JTextField(20);
    private final JComboBox<Option> status = new JComboBox<>();
    private final JTable table = new JTable();

    public LocacoesPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        status.addItem(new Option(0, "TODOS"));
        Arrays.asList("ABERTA", "ATRASADA", "DEVOLVIDA", "CANCELADA").forEach(s -> status.addItem(new Option(0, s)));
        add(Ui.toolbar(new JLabel("Busca:"), filtro, new JLabel("Status:"), status,
                Ui.button("Pesquisar", this::refresh),
                Ui.button("Nova locação", this::nova),
                Ui.button("Ver itens", this::itens),
                Ui.button("Cancelar", this::cancelar),
                Ui.button("Atrasos", this::atrasos),
                Ui.button("Atualizar", this::refresh)), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        String selected = Ui.comboLabel(status).isEmpty() ? "TODOS" : Ui.comboLabel(status);
        Ui.setData(table, new String[]{"Cód.", "Cliente", "Data", "Previsão", "Status", "Valor", "Pago", "Filmes"},
                controller.locacoes(selected, filtro.getText()));
    }

    private void nova() {
        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(this), "Nova locação",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(new Dimension(620, 560));
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.anchor = GridBagConstraints.WEST;
        c.gridx = 0; c.gridy = 0; fields.add(new JLabel("Cliente:"), c);
        JComboBox<Option> clientes = new JComboBox<>();
        for (Cliente cliente : controller.clientes("")) {
            clientes.addItem(new Option(cliente.id(), cliente.nome() + " - " + cliente.cpf()));
        }
        c.gridx = 1; fields.add(clientes, c);
        c.gridx = 0; c.gridy = 1; fields.add(new JLabel("Devolução prevista:"), c);
        JSpinner date = new JSpinner(new SpinnerDateModel(new Date(), null, null, java.util.Calendar.DAY_OF_MONTH));
        date.setEditor(new JSpinner.DateEditor(date, "dd/MM/yyyy"));
        c.gridx = 1; fields.add(date, c);
        c.gridx = 0; c.gridy = 2; fields.add(new JLabel("Desconto (R$):"), c);
        JSpinner desconto = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 100000.0, 0.01));
        c.gridx = 1; fields.add(desconto, c);
        c.gridx = 0; c.gridy = 3; fields.add(new JLabel("Forma de pagamento:"), c);
        JComboBox<Option> forma = new JComboBox<>();
        Arrays.asList("DINHEIRO", "PIX", "CARTAO", "BOLETO").forEach(f -> forma.addItem(new Option(0, f)));
        c.gridx = 1; fields.add(forma, c);
        c.gridx = 0; c.gridy = 4; fields.add(new JLabel("Pagar agora:"), c);
        JCheckBox pagar = new JCheckBox();
        c.gridx = 1; fields.add(pagar, c);
        c.gridx = 0; c.gridy = 5; fields.add(new JLabel("Filmes disponíveis (selecione um ou vários):"), c);
        DefaultListModel<Option> model = new DefaultListModel<>();
        for (Filme f : controller.filmes("", 0, 0, true)) {
            model.addElement(new Option(f.id(), f.titulo() + " - " + Format.money(f.valorLocacao())));
        }
        JList<Option> filmes = new JList<>(model);
        filmes.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        filmes.setPreferredSize(new java.awt.Dimension(360, 180));
        c.gridx = 1; fields.add(new JScrollPane(filmes), c);
        c.gridx = 0; c.gridy = 6; fields.add(new JLabel("Observações:"), c);
        JTextArea obs = new JTextArea(3, 24);
        obs.setLineWrap(true);
        c.gridx = 1; fields.add(new JScrollPane(obs), c);
        dialog.add(fields, BorderLayout.CENTER);
        dialog.add(Ui.toolbar(
                Ui.button("Confirmar locação", () -> {
                    if (clientes.getItemCount() == 0) throw new util.AppException("Cadastre um cliente antes de locar.");
                    if (filmes.getSelectedValuesList().isEmpty()) throw new util.AppException("Selecione ao menos um filme.");
                    LocalDate prevista = ((Date) date.getValue()).toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                    List<Integer> ids = filmes.getSelectedValuesList().stream().map(Option::id).toList();
                    long id = controller.locar(FormDialog.id(java.util.Map.of("c", clientes.getSelectedItem()), "c"),
                            ids, prevista, BigDecimal.valueOf(FormDialog.decimal(java.util.Map.of("d", desconto.getValue()), "d")),
                            Ui.comboLabel(forma), pagar.isSelected(), obs.getText());
                    dialog.dispose();
                    refresh();
                    Ui.info(this, "Locação #" + id + " registrada com sucesso.");
                }),
                Ui.button("Cancelar", dialog::dispose)), BorderLayout.SOUTH);
        dialog.setVisible(true);
    }

    private void itens() {
        int id = Ui.selectedId(table);
        var items = controller.itensLocacao(id);
        JTable t = Ui.table(new String[]{"Cód.", "Exemplar", "Filme", "Valor", "Status"},
                items.stream().map(i -> new Object[]{i.id(), i.exemplarId(), i.filmeId(),
                        Format.money(i.valorUnitario()), i.status()}).toList());
        Ui.info(this, new JScrollPane(t), "Itens da locação #" + id, javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }

    private void cancelar() {
        int id = Ui.selectedId(table);
        if (Ui.confirm(this, "Confirma o cancelamento da locação #" + id + "?")) {
            controller.cancelarLocacao(id);
            refresh();
        }
    }

    private void atrasos() {
        Ui.info(this, new JScrollPane(Ui.table(new String[]{"Cód.", "Cliente", "Previsão", "Dias"},
                controller.atrasos())), "Locações atrasadas", javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }
}
