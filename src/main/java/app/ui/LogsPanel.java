package app.ui;

import controller.SnoopController;
import java.awt.BorderLayout;
import java.util.Arrays;
import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import model.Option;
import util.Format;

public final class LogsPanel extends JPanel implements Refreshable {
    private final SnoopController controller;
    private final JComboBox<Option> nivel = new JComboBox<>();
    private final JTextField modulo = new JTextField(14);
    private final JComboBox<Option> limite = new JComboBox<>();
    private final JTable table = new JTable();

    public LogsPanel(SnoopController controller) {
        this.controller = controller;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(8, 16, 16, 16));
        Arrays.asList("TODOS", "INFO", "AVISO", "ERRO", "SEGURANCA").forEach(s -> nivel.addItem(new Option(0, s)));
        Arrays.asList("100", "300", "1000").forEach(s -> limite.addItem(new Option(0, s)));
        limite.setSelectedItem(new Option(0, "300"));
        add(Ui.header("Auditoria do sistema", "Histórico de ações, acessos e eventos de segurança",
                new JLabel("Nível:"), nivel, new JLabel("Módulo:"), modulo, new JLabel("Limite:"), limite,
                Ui.button("Pesquisar", this::refresh), Ui.button("Atualizar", this::refresh)), BorderLayout.NORTH);
        add(Ui.card(new JScrollPane(table)), BorderLayout.CENTER);
        refresh();
    }

    @Override
    public void refresh() {
        Ui.setData(table, new String[]{"Cód.", "Data", "Usuário", "Módulo", "Ação", "Nível", "Detalhes"},
                controller.logs(Ui.comboLabel(nivel), modulo.getText(),
                        Integer.parseInt(Ui.comboLabel(limite))).stream()
                        .map(l -> new Object[]{l.id(), Format.dateTime(l.dataAcao()), l.usuarioId(), l.modulo(),
                                l.acao(), l.nivel(), l.detalhes()}).toList());
    }
}
