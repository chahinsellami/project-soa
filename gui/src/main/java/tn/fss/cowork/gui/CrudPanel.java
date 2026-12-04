package tn.fss.cowork.gui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * One tab of the app: a table of the resources at {@code path} plus a form to create, update and delete them.
 * Every action is one REST call; the server's error message is shown when it fails.
 */
public class CrudPanel extends JPanel {

    /** A table column, read from each JSON row with a JSON pointer such as "/member/fullName". */
    public record Column(String title, String pointer) {}

    /** A form field sent as {@code key}; filled from the selected row with {@code pointer}. */
    public record Field(String key, String label, String pointer, String[] options, boolean number) {
        static Field text(String key, String label) { return new Field(key, label, "/" + key, null, false); }
        static Field number(String key, String label, String pointer) { return new Field(key, label, pointer, null, true); }
        static Field choice(String key, String label, String... options) { return new Field(key, label, "/" + key, options, false); }
    }

    public interface RowAction {
        void run(JsonNode selectedRow) throws Exception;

        interface Simple {
            void run() throws Exception;
        }
    }

    final RestApi api;
    final String path;
    private final List<Column> columns;
    private final List<Field> fields;
    private final List<JComponent> inputs = new ArrayList<>();
    private final DefaultTableModel model;
    private final JTable table;
    private final JLabel status = new JLabel(" ");
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private List<JsonNode> rows = List.of();

    public CrudPanel(RestApi api, String path, List<Column> columns, List<Field> fields) {
        super(new BorderLayout(8, 8));
        this.api = api;
        this.path = path;
        this.columns = columns;
        this.fields = fields;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        model = new DefaultTableModel(columns.stream().map(Column::title).toArray(), 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) fillForm(selected());
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        for (Field f : fields) {
            JLabel label = new JLabel(f.label());
            JComponent input = f.options() != null ? new JComboBox<>(f.options()) : new JTextField(16);
            label.setLabelFor(input); // screen readers announce the label with the field
            form.add(label);
            form.add(input);
            inputs.add(input);
        }
        JPanel east = new JPanel(new BorderLayout());
        east.add(form, BorderLayout.NORTH);
        add(east, BorderLayout.EAST);

        button("Refresh", this::refresh);
        button("Add", () -> {
            JsonNode created = api.post(path, formJson());
            refresh();
            ok("Created #" + created.path("id").asText());
        });
        button("Update", () -> {
            JsonNode row = requireSelection();
            api.put(path + "/" + row.path("id").asText(), formJson());
            refresh();
            ok("Updated #" + row.path("id").asText());
        });
        button("Delete", () -> {
            JsonNode row = requireSelection();
            if (JOptionPane.showConfirmDialog(this, "Delete #" + row.path("id").asText() + "?", "Confirm",
                    JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
            api.delete(path + "/" + row.path("id").asText());
            refresh();
            ok("Deleted #" + row.path("id").asText());
        });
        button("Clear form", () -> {
            table.clearSelection();
            fillForm(null);
        });

        JPanel south = new JPanel(new BorderLayout());
        south.add(buttons, BorderLayout.NORTH);
        south.add(status, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
    }

    /** Adds a button that acts on the selected row (e.g. "Create invoice"). */
    public void addRowAction(String label, RowAction action) {
        button(label, () -> action.run(requireSelection()));
    }

    // shortcut: calls run on the Swing thread, fine for a local server; use SwingWorker if the server is remote/slow
    private void button(String label, RowAction.Simple action) {
        JButton b = new JButton(label);
        b.addActionListener(e -> {
            try {
                action.run();
            } catch (Exception ex) {
                error(ex.getMessage());
            }
        });
        buttons.add(b);
    }

    public void refresh() throws RestApi.ApiError {
        JsonNode list = api.get(path);
        rows = new ArrayList<>();
        model.setRowCount(0);
        for (JsonNode row : list) {
            rows.add(row);
            model.addRow(columns.stream().map(c -> text(row.at(c.pointer()))).toArray());
        }
        ok(rows.size() + " item(s) loaded from " + path);
    }

    private JsonNode selected() {
        int i = table.getSelectedRow();
        return i < 0 ? null : rows.get(table.convertRowIndexToModel(i));
    }

    private JsonNode requireSelection() throws RestApi.ApiError {
        JsonNode row = selected();
        if (row == null) throw new RestApi.ApiError("Select a row in the table first");
        return row;
    }

    @SuppressWarnings("unchecked")
    private void fillForm(JsonNode row) {
        for (int i = 0; i < fields.size(); i++) {
            String value = row == null ? "" : text(row.at(fields.get(i).pointer()));
            if (inputs.get(i) instanceof JTextField t) t.setText(value);
            else if (!value.isEmpty()) ((JComboBox<String>) inputs.get(i)).setSelectedItem(value);
        }
    }

    private ObjectNode formJson() {
        ObjectNode json = RestApi.JSON.createObjectNode();
        for (int i = 0; i < fields.size(); i++) {
            Field f = fields.get(i);
            String value = inputs.get(i) instanceof JTextField t ? t.getText().trim()
                    : (String) ((JComboBox<?>) inputs.get(i)).getSelectedItem();
            if (value == null || value.isEmpty()) continue; // absent -> the server says which field is required
            if (f.number() && value.matches("-?[0-9]+(\\.[0-9]+)?")) json.put(f.key(), new BigDecimal(value));
            else json.put(f.key(), value);
        }
        return json;
    }

    private static String text(JsonNode n) {
        return n == null || n.isMissingNode() || n.isNull() ? "" : n.asText();
    }

    void ok(String message) {
        status.setForeground(new Color(0, 110, 0));
        status.setText(message);
    }

    void error(String message) {
        status.setForeground(new Color(170, 0, 0));
        status.setText(message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
