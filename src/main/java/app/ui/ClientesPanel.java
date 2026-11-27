package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import model.Cliente;
import model.Option;
import util.Format;

public final class ClientesPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JTextField busca = new JTextField(22);
    private final JTable table = new JTable();

    public ClientesPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 12, 12, 12));
        add(Ui.toolbar(new JLabel("Busca:"), busca,
                Ui.button("Pesquisar", this::refresh),
                Ui.button("Novo", this::novo),
                Ui.button("Editar", this::editar),
                Ui.button("Excluir", this::excluir),
                Ui.button("Situação", this::situacao),
                Ui.button("Histórico", this::historico)), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        List<Cliente> list = controller.clientes(busca.getText());
        Object[][] rows = list.stream().map(c -> new Object[]{c.id(), c.nome(), c.cpf(),
                Format.date(c.dataNascimento()), c.telefone(), c.email(), c.cidade(), c.situacao(),
                Format.money(controller.dividaCliente(c.id()))}).toArray(Object[][]::new);
        Ui.setData(table, new String[]{"Cód.", "Nome", "CPF", "Nascimento", "Telefone", "E-mail", "Cidade",
                "Situação", "Dívida"}, Arrays.asList(rows));
    }

    private List<FormDialog.Field> fields(Cliente c) {
        return List.of(
                FormDialog.Field.text("nome", "Nome completo", c.nome()),
                FormDialog.Field.text("cpf", "CPF", c.cpf()),
                FormDialog.Field.text("rg", "RG", c.rg()),
                FormDialog.Field.date("nascimento", "Data de nascimento", c.dataNascimento() == null ? LocalDate.now() : c.dataNascimento()),
                FormDialog.Field.text("telefone", "Telefone", c.telefone()),
                FormDialog.Field.text("whatsapp", "WhatsApp", c.whatsapp()),
                FormDialog.Field.text("email", "E-mail", c.email()),
                FormDialog.Field.text("cep", "CEP", c.cep()),
                FormDialog.Field.text("endereco", "Endereço", c.endereco()),
                FormDialog.Field.text("numero", "Número", c.numero()),
                FormDialog.Field.text("bairro", "Bairro", c.bairro()),
                FormDialog.Field.text("cidade", "Cidade", c.cidade()),
                FormDialog.Field.text("estado", "Estado (UF)", c.estado()),
                FormDialog.Field.combo("situacao", "Situação", List.of(
                        new Option(0, "ATIVO"), new Option(0, "BLOQUEADO"),
                        new Option(0, "INADIMPLENTE"), new Option(0, "INATIVO")),
                        c.situacao() == null ? "ATIVO" : c.situacao()),
                FormDialog.Field.area("observacoes", "Observações", c.observacoes()));
    }

    private Cliente empty() {
        return new Cliente(0, "", "", null, null, null, null, null, null, null, null, null, null, null,
                null, null, "ATIVO", false);
    }

    private Cliente toCliente(int id, Map<String, Object> v) {
        return new Cliente(id, FormDialog.str(v, "nome"), FormDialog.str(v, "cpf"), FormDialog.str(v, "rg"),
                FormDialog.date(v, "nascimento"), FormDialog.str(v, "telefone"), FormDialog.str(v, "whatsapp"),
                FormDialog.str(v, "email"), FormDialog.str(v, "cep"), FormDialog.str(v, "endereco"),
                FormDialog.str(v, "numero"), FormDialog.str(v, "bairro"), FormDialog.str(v, "cidade"),
                FormDialog.str(v, "estado"), null, FormDialog.str(v, "observacoes"),
                FormDialog.str(v, "situacao"), false);
    }

    private void novo() {
        FormDialog dialog = new FormDialog(this, "Novo cliente", fields(empty()), x -> null);
        Map<String, Object> v = dialog.showForm();
        if (v != null) {
            controller.salvarCliente(toCliente(0, v));
            refresh();
        }
    }

    private void editar() {
        int id = Ui.selectedId(table);
        FormDialog dialog = new FormDialog(this, "Editar cliente", fields(controller.cliente(id)), x -> null);
        Map<String, Object> v = dialog.showForm();
        if (v != null) {
            controller.salvarCliente(toCliente(id, v));
            refresh();
        }
    }

    private void excluir() {
        int id = Ui.selectedId(table);
        if (Ui.confirm(this, "Confirma a exclusão lógica do cliente #" + id + "?")) {
            controller.excluirCliente(id);
            refresh();
        }
    }

    private void situacao() {
        int id = Ui.selectedId(table);
        String value = Ui.input(this, "Nova situação (ATIVO, BLOQUEADO, INADIMPLENTE, INATIVO):");
        if (value != null) {
            controller.clienteSituacao(id, value.trim().toUpperCase());
            refresh();
        }
    }

    private void historico() {
        int id = Ui.selectedId(table);
        Cliente c = controller.cliente(id);
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        JTable locacoes = Ui.table(new String[]{"Cód.", "Data", "Previsão", "Status", "Valor", "Pago"},
                controller.historicoLocacoes(id));
        JTable financeiro = Ui.table(new String[]{"Cód.", "Data", "Tipo", "Valor", "Info"},
                controller.historicoFinanceiro(id));
        panel.add(new JLabel("<html><b>" + c.nome() + "</b> - dívida: " + Format.money(controller.dividaCliente(id))
                + "</html>"), BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout());
        center.add(new JScrollPane(locacoes), BorderLayout.NORTH);
        center.add(new JScrollPane(financeiro), BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);
        javax.swing.JOptionPane.showMessageDialog(this, panel, "Histórico do cliente",
                javax.swing.JOptionPane.INFORMATION_MESSAGE);
    }
}
