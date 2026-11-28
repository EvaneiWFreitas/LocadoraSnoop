package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.Arrays;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import model.Option;
import util.Format;

public final class DevolucoesPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JTable table = new JTable();

    public DevolucoesPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));
        add(Ui.header("Devoluções", "Baixa de exemplares, multas e estorno de locações",
                Ui.button("Registrar devolução", this::registrar),
                Ui.button("Excluir devolução", this::excluir),
                Ui.button("Atualizar", this::refresh)), BorderLayout.NORTH);
        add(Ui.card(new JScrollPane(table)), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        Ui.setData(table, new String[]{"Cód.", "Locação", "Cliente", "Data", "Dias atraso", "Multa", "Pago"},
                controller.devolucoes());
    }

    private void excluir() {
        int id = Ui.selectedId(table);
        if (Ui.confirm(this, "Excluir devolução #" + id
                + "? A locação voltará a ficar aberta e estoque/multas serão estornados.")) {
            controller.excluirDevolucao(id);
            refresh();
            Ui.info(this, "Devolução #" + id + " excluída.");
        }
    }

    private void registrar() {
        JDialog dialog = new JDialog(javax.swing.SwingUtilities.getWindowAncestor(this), "Registrar devolução",
                JDialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(new Dimension(560, 340));
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());
        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0; c.gridy = 0; form.add(new JLabel("Locação:"), c);
        JComboBox<Option> locacoes = new JComboBox<>();
        controller.locacoes("ABERTA", "").forEach(row -> locacoes.addItem(new Option(
                (Integer) row[0], "Locação #" + row[0] + " - " + row[1])));
        controller.locacoes("ATRASADA", "").forEach(row -> locacoes.addItem(new Option(
                (Integer) row[0], "Locação #" + row[0] + " - " + row[1])));
        c.gridx = 1; form.add(locacoes, c);
        c.gridx = 0; c.gridy = 1; form.add(new JLabel("Pagar multa automaticamente:"), c);
        JCheckBox pagar = new JCheckBox();
        c.gridx = 1; form.add(pagar, c);
        c.gridx = 0; c.gridy = 2; form.add(new JLabel("Forma de pagamento:"), c);
        JComboBox<Option> forma = new JComboBox<>();
        Arrays.asList("DINHEIRO", "PIX", "CARTAO", "BOLETO").forEach(f -> forma.addItem(new Option(0, f)));
        c.gridx = 1; form.add(forma, c);
        c.gridx = 0; c.gridy = 3; form.add(new JLabel("Observações:"), c);
        JTextArea obs = new JTextArea(3, 22);
        obs.setLineWrap(true);
        c.gridx = 1; form.add(new JScrollPane(obs), c);
        dialog.add(form, BorderLayout.CENTER);
        dialog.add(Ui.toolbar(
                Ui.button("Confirmar devolução", () -> {
                    if (locacoes.getItemCount() == 0) {
                        throw new util.AppException("Não há locações abertas para devolução.");
                    }
                    long id = controller.devolver(FormDialog.id(Map.of("l", locacoes.getSelectedItem()), "l"),
                            pagar.isSelected(), Ui.comboLabel(forma), obs.getText());
                    dialog.dispose();
                    refresh();
                    Ui.info(this, "Devolução #" + id + " registrada. ");
                }),
                Ui.button("Cancelar", dialog::dispose)), BorderLayout.SOUTH);
        dialog.setVisible(true);
    }
}
