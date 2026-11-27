package app.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.text.DateFormatter;
import model.Option;
import util.AppException;

public final class FormDialog extends JDialog {
    public enum Type { TEXT, PASSWORD, AREA, DATE, INT, DECIMAL, COMBO, CHECK, LABEL }

    public record Field(String key, String label, Type type, Object value, List<Option> options) {
        public static Field text(String key, String label, Object value) {
            return new Field(key, label, Type.TEXT, value, null);
        }
        public static Field password(String key, String label) {
            return new Field(key, label, Type.PASSWORD, "", null);
        }
        public static Field area(String key, String label, Object value) {
            return new Field(key, label, Type.AREA, value, null);
        }
        public static Field date(String key, String label, Object value) {
            return new Field(key, label, Type.DATE, value, null);
        }
        public static Field integer(String key, String label, Object value) {
            return new Field(key, label, Type.INT, value, null);
        }
        public static Field decimal(String key, String label, Object value) {
            return new Field(key, label, Type.DECIMAL, value, null);
        }
        public static Field combo(String key, String label, List<Option> options, Object selected) {
            return new Field(key, label, Type.COMBO, selected, options);
        }
        public static Field check(String key, String label, boolean value) {
            return new Field(key, label, Type.CHECK, value, null);
        }
        public static Field label(String key, String label, Object value) {
            return new Field(key, label, Type.LABEL, value, null);
        }
    }

    public interface Validator {
        String validate(Map<String, Object> values);
    }

    private final Map<String, JComponent> components = new LinkedHashMap<>();
    private final List<Field> fields;
    private final Validator validator;
    private Map<String, Object> result;

    public FormDialog(java.awt.Component parent, String title, List<Field> fields, Validator validator) {
        super(SwingUtilities.getWindowAncestor(parent), title, ModalityType.APPLICATION_MODAL);
        this.fields = fields;
        this.validator = validator;
        setSize(new Dimension(620, Math.min(760, 180 + fields.size() * 42)));
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());
        add(buildFields(), BorderLayout.CENTER);
        add(buildButtons(), BorderLayout.SOUTH);
    }

    private JPanel buildFields() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        int row = 0;
        for (Field field : fields) {
            c.gridx = 0;
            c.gridy = row;
            c.weightx = 0;
            c.fill = GridBagConstraints.NONE;
            panel.add(new JLabel(field.label()), c);
            c.gridx = 1;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            JComponent component = createComponent(field);
            components.put(field.key(), component);
            panel.add(component, c);
            row++;
        }
        return panel;
    }

    private JComponent createComponent(Field field) {
        switch (field.type()) {
            case PASSWORD:
                return new JPasswordField(24);
            case AREA: {
                JTextArea area = new JTextArea(3, 24);
                area.setLineWrap(true);
                area.setWrapStyleWord(true);
                if (field.value() != null) area.setText(String.valueOf(field.value()));
                JScrollPane scroll = new JScrollPane(area);
                components.put(field.key() + ":area", area);
                return scroll;
            }
            case DATE: {
                LocalDate initial = field.value() instanceof LocalDate d ? d : LocalDate.now();
                Date date = Date.from(initial.atStartOfDay(ZoneId.systemDefault()).toInstant());
                JSpinner spinner = new JSpinner(new SpinnerDateModel(date, null, null, java.util.Calendar.DAY_OF_MONTH));
                JSpinner.DateEditor editor = new JSpinner.DateEditor(spinner, "dd/MM/yyyy");
                spinner.setEditor(editor);
                return spinner;
            }
            case INT:
                return new JSpinner(new SpinnerNumberModel(number(field.value(), 0).intValue(), 0, Integer.MAX_VALUE, 1));
            case DECIMAL:
                return new JSpinner(new SpinnerNumberModel(number(field.value(), 0).doubleValue(), 0.0, 1_000_000.0, 0.01));
            case COMBO: {
                JComboBox<Option> combo = new JComboBox<>();
                if (field.options() != null) {
                    field.options().forEach(combo::addItem);
                    if (field.value() != null) {
                        String target = String.valueOf(field.value());
                        for (int i = 0; i < combo.getItemCount(); i++) {
                            Option o = combo.getItemAt(i);
                            if (String.valueOf(o.id()).equals(target) || o.label().equals(target)) {
                                combo.setSelectedIndex(i);
                                break;
                            }
                        }
                    }
                }
                return combo;
            }
            case CHECK: {
                JCheckBox check = new JCheckBox();
                check.setSelected(Boolean.TRUE.equals(field.value()));
                return check;
            }
            case LABEL: {
                JLabel label = new JLabel(field.value() == null ? "-" : String.valueOf(field.value()));
                return label;
            }
            default: {
                JTextField text = new JTextField(24);
                if (field.value() != null) text.setText(String.valueOf(field.value()));
                return text;
            }
        }
    }

    private JPanel buildButtons() {
        JPanel panel = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT));
        JButton cancel = Ui.button("Cancelar", () -> {
            result = null;
            dispose();
        });
        JButton ok = Ui.button("Salvar", () -> {
            Map<String, Object> values = read();
            if (validator != null) {
                String error = validator.validate(values);
                if (error != null && !error.isBlank()) {
                    Ui.error(this, error);
                    return;
                }
            }
            result = values;
            dispose();
        });
        panel.add(cancel);
        panel.add(ok);
        getRootPane().setDefaultButton(ok);
        return panel;
    }

    private Map<String, Object> read() {
        Map<String, Object> values = new LinkedHashMap<>();
        for (Field field : fields) {
            JComponent component = components.get(field.key());
            if (component == null) continue;
            Object value = switch (field.type()) {
                case PASSWORD -> new String(((JPasswordField) component).getPassword());
                case AREA -> ((JTextArea) components.get(field.key() + ":area")).getText();
                case DATE -> ((JSpinner) component).getValue() instanceof Date d
                        ? d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate() : LocalDate.now();
                case INT -> ((JSpinner) component).getValue();
                case DECIMAL -> ((JSpinner) component).getValue();
                case COMBO -> ((JComboBox<?>) component).getSelectedItem();
                case CHECK -> ((JCheckBox) component).isSelected();
                case LABEL -> ((JLabel) component).getText();
                default -> ((JTextField) component).getText();
            };
            values.put(field.key(), value);
        }
        return values;
    }

    public Map<String, Object> showForm() {
        setVisible(true);
        return result;
    }

    public static String str(Map<String, Object> values, String key) {
        Object value = values.get(key);
        if (value instanceof Option option) {
            return option.id() == 0 ? option.label() : String.valueOf(option.id());
        }
        return value == null ? "" : String.valueOf(value);
    }

    public static int id(Map<String, Object> values, String key) {
        Object value = values.get(key);
        if (value instanceof Option option) {
            return option.id();
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(value));
        } catch (Exception e) {
            return 0;
        }
    }

    public static double decimal(Map<String, Object> values, String key) {
        Object value = values.get(key);
        return value instanceof Number number ? number.doubleValue() : 0;
    }

    public static boolean bool(Map<String, Object> values, String key) {
        return Boolean.TRUE.equals(values.get(key));
    }

    public static LocalDate date(Map<String, Object> values, String key) {
        Object value = values.get(key);
        return value instanceof LocalDate d ? d : LocalDate.now();
    }

    private static Double number(Object value, double fallback) {
        if (value instanceof Number n) return n.doubleValue();
        try {
            return Double.parseDouble(String.valueOf(value));
        } catch (Exception e) {
            return fallback;
        }
    }
}
