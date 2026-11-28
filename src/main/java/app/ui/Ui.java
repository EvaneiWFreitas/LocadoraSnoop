package app.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;
import util.AppException;

public final class Ui {
    private Ui() {
    }

    public static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> {
            try {
                action.run();
            } catch (AppException ex) {
                error(SwingUtilities.getWindowAncestor(button), ex.getMessage());
            } catch (Exception ex) {
                error(SwingUtilities.getWindowAncestor(button), "Erro inesperado: " + ex.getMessage());
            }
        });
        return button;
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "LOCADORA SNOOP", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "LOCADORA SNOOP", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void info(Component parent, Object message, String title, int type) {
        JOptionPane.showMessageDialog(parent, message, title, type);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirmar", JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    public static String input(Component parent, String message) {
        return JOptionPane.showInputDialog(parent, message, "LOCADORA SNOOP", JOptionPane.QUESTION_MESSAGE);
    }

    public static JPanel toolbar(Component... components) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        for (Component c : components) {
            panel.add(c);
        }
        return panel;
    }

    public static JPanel header(String text, String subtitle, Component... actions) {
        JPanel panel = new JPanel(new BorderLayout(12, 6));
        JPanel titles = new JPanel();
        titles.setLayout(new BoxLayout(titles, BoxLayout.Y_AXIS));
        JLabel title = new JLabel(text);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 22f));
        JLabel sub = new JLabel(subtitle);
        sub.setFont(sub.getFont().deriveFont(13f));
        sub.setForeground(UIManager.getColor("Label.disabledForeground"));
        titles.add(title);
        titles.add(Box.createVerticalStrut(2));
        titles.add(sub);
        panel.add(titles, BorderLayout.WEST);
        if (actions.length > 0) {
            panel.add(toolbar(actions), BorderLayout.EAST);
        }
        return panel;
    }

    public static JPanel card(Component content) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            public void updateUI() {
                super.updateUI();
                setBackground(UIManager.getColor("Panel.background"));
            }
        };
        panel.setBackground(UIManager.getColor("Panel.background"));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(borderColor(), 1, true),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        panel.add(content, BorderLayout.CENTER);
        return panel;
    }

    public static Color borderColor() {
        Color border = UIManager.getColor("Component.borderColor");
        return border == null ? new Color(220, 220, 220) : border;
    }

    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.setFont(label.getFont().deriveFont(Font.BOLD, 20f));
        label.setBorder(BorderFactory.createEmptyBorder(12, 16, 8, 16));
        return label;
    }

    public static JTable table(String[] columns, List<Object[]> rows) {
        JTable table = new JTable(new DefaultTableModel(toArray(rows), columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        styleTable(table);
        table.setAutoCreateRowSorter(true);
        return table;
    }

    public static void setData(JTable table, String[] columns, List<Object[]> rows) {
        table.setModel(new DefaultTableModel(toArray(rows), columns) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        });
        styleTable(table);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowGrid(false);
    }

    public static Object[][] toArray(List<Object[]> rows) {
        return rows.toArray(new Object[0][]);
    }

    public static List<Object[]> rows(List<List<Object>> rows) {
        return rows.stream().map(r -> r.toArray(new Object[0])).toList();
    }

    public static String comboLabel(javax.swing.JComboBox<?> combo) {
        Object value = combo.getSelectedItem();
        if (value instanceof model.Option option) {
            return option.label();
        }
        return value == null ? "" : String.valueOf(value);
    }

    public static int selectedId(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new AppException("Selecione um registro na tabela.");
        }
        Object value = table.getValueAt(row, 0);
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (NumberFormatException e) {
            throw new AppException("Registro inválido.");
        }
    }

    public static JScrollPane scroll(JTable table) {
        return new JScrollPane(table);
    }
}
