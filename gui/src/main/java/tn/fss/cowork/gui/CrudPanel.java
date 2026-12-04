package tn.fss.cowork.gui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * One tab of the app (Spaces, Members or Reservations).
 *
 *   +-------------------------------+--------------+
 *   |  table of items (from REST)   |  form fields |
 *   +-------------------------------+--------------+
 *   | Refresh  Add  Update  Delete  Clear form     |
 *   | status line (green = ok, red = error)        |
 *   +----------------------------------------------+
 *
 * The same class is used for the three tabs: each tab only says which columns and which fields it has.
 * Every button sends one HTTP request to the REST service (see RestApi).
 */
public class CrudPanel extends JPanel {

    /**
     * A column of the table.
     * title    = the header shown, e.g. "Member"
     * readFrom = where to read the value in the JSON of a row, e.g. "/member/fullName"
     *            (this is a "JSON pointer": /member/fullName means json.member.fullName)
     */
    public record Column(String title, String readFrom) {}

    /**
     * A field of the form.
     * label    = the text shown next to the field
     * jsonKey  = the name sent to the server, e.g. "memberId"
     * readFrom = where to read its value when a row is selected, e.g. "/member/id"
     * choices  = a list for a drop-down box, or null for a normal text field
     */
    public record Field(String label, String jsonKey, String readFrom, String[] choices) {}

    /** Something to do with the selected row (used for the "Create invoice" button). */
    public interface RowAction {
        void run(JsonNode selectedRow) throws Exception;
    }

    /** What a button does. It may throw an error: the error message is then shown to the user. */
    private interface ButtonAction {
        void run() throws Exception;
    }

    private final RestApi api;
    private final String path;                                  // e.g. "/spaces"
    private final List<Column> columns;
    private final List<Field> fields;
    private final List<JComponent> inputs = new ArrayList<>();  // one text field or combo box per Field
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JLabel statusLine = new JLabel(" ");
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private List<JsonNode> rows = new ArrayList<>();            // the JSON of each table row

    public CrudPanel(RestApi api, String path, List<Column> columns, List<Field> fields) {
        super(new BorderLayout(8, 8));
        this.api = api;
        this.path = path;
        this.columns = columns;
        this.fields = fields;
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // ----- The table (center) -----
        String[] titles = new String[columns.size()];
        for (int i = 0; i < columns.size(); i++) {
            titles[i] = columns.get(i).title();
        }
        tableModel = new DefaultTableModel(titles, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;   // the table is read-only: changes go through the form
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        // When the user clicks a row, copy its values into the form
        table.getSelectionModel().addListSelectionListener(event -> {
            if (!event.getValueIsAdjusting()) {
                fillForm(selectedRow());
            }
        });
        add(new JScrollPane(table), BorderLayout.CENTER);

        // ----- The form (right) -----
        JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
        for (Field field : fields) {
            JLabel label = new JLabel(field.label());
            JComponent input;
            if (field.choices() != null) {
                input = new JComboBox<>(field.choices());
            } else {
                input = new JTextField(16);
            }
            label.setLabelFor(input);   // screen readers read the label with the field
            form.add(label);
            form.add(input);
            inputs.add(input);
        }
        JPanel right = new JPanel(new BorderLayout());
        right.add(form, BorderLayout.NORTH);
        add(right, BorderLayout.EAST);

        // ----- The buttons (bottom) -----
        addButton("Refresh", this::refresh);
        addButton("Add", this::addItem);
        addButton("Update", this::updateItem);
        addButton("Delete", this::deleteItem);
        addButton("Clear form", () -> {
            table.clearSelection();
            fillForm(null);
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(buttons, BorderLayout.NORTH);
        bottom.add(statusLine, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);
    }

    /** READ: GET /spaces, then show every item in the table. */
    public void refresh() throws RestApi.ApiError {
        JsonNode list = api.get(path);
        rows = new ArrayList<>();
        tableModel.setRowCount(0);   // empty the table
        for (JsonNode row : list) {
            rows.add(row);
            Object[] cells = new Object[columns.size()];
            for (int i = 0; i < columns.size(); i++) {
                cells[i] = textAt(row, columns.get(i).readFrom());
            }
            tableModel.addRow(cells);
        }
        showSuccess(rows.size() + " item(s) loaded from " + path);
    }

    /** CREATE: POST /spaces with the form as JSON. */
    private void addItem() throws RestApi.ApiError {
        JsonNode created = api.post(path, formToJson());
        refresh();
        showSuccess("Created #" + created.path("id").asText());
    }

    /** UPDATE: PUT /spaces/{id} with the form as JSON. */
    private void updateItem() throws RestApi.ApiError {
        String id = requireSelectedRow().path("id").asText();
        api.put(path + "/" + id, formToJson());
        refresh();
        showSuccess("Updated #" + id);
    }

    /** DELETE: DELETE /spaces/{id}, after asking the user to confirm. */
    private void deleteItem() throws RestApi.ApiError {
        String id = requireSelectedRow().path("id").asText();
        int answer = JOptionPane.showConfirmDialog(this, "Delete #" + id + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        api.delete(path + "/" + id);
        refresh();
        showSuccess("Deleted #" + id);
    }

    /** Adds an extra button that works on the selected row (e.g. "Create invoice (SOAP)"). */
    public void addRowAction(String label, RowAction action) {
        addButton(label, () -> action.run(requireSelectedRow()));
    }

    /** Creates a button. If its action fails, the error message is shown in red and in a dialog. */
    // shortcut: the request runs on the Swing thread, fine with a local server; use SwingWorker for a slow remote one
    private void addButton(String label, ButtonAction action) {
        JButton button = new JButton(label);
        button.addActionListener(event -> {
            try {
                action.run();
            } catch (Exception error) {
                showError(error.getMessage());
            }
        });
        buttons.add(button);
    }

    private JsonNode selectedRow() {
        int index = table.getSelectedRow();
        if (index < 0) return null;
        return rows.get(index);
    }

    private JsonNode requireSelectedRow() throws RestApi.ApiError {
        JsonNode row = selectedRow();
        if (row == null) {
            throw new RestApi.ApiError("Select a row in the table first");
        }
        return row;
    }

    /** Copies the values of a row into the form (or empties the form if row is null). */
    @SuppressWarnings("unchecked")
    private void fillForm(JsonNode row) {
        for (int i = 0; i < fields.size(); i++) {
            String value = (row == null) ? "" : textAt(row, fields.get(i).readFrom());
            JComponent input = inputs.get(i);
            if (input instanceof JTextField textField) {
                textField.setText(value);
            } else if (!value.isEmpty()) {
                ((JComboBox<String>) input).setSelectedItem(value);
            }
        }
    }

    /**
     * Turns the form into JSON, e.g. {"name":"Room A","kind":"MEETING_ROOM","capacity":"6"}.
     * Every value is sent as text; the server converts "6" to the number 6 by itself.
     * Empty fields are not sent, so the server says which required field is missing.
     */
    private ObjectNode formToJson() {
        ObjectNode json = RestApi.JSON.createObjectNode();
        for (int i = 0; i < fields.size(); i++) {
            JComponent input = inputs.get(i);
            String value;
            if (input instanceof JTextField textField) {
                value = textField.getText().trim();
            } else {
                value = (String) ((JComboBox<?>) input).getSelectedItem();
            }
            if (value != null && !value.isEmpty()) {
                json.put(fields.get(i).jsonKey(), value);
            }
        }
        return json;
    }

    /** Reads a value in the JSON with a pointer like "/member/fullName"; "" if it is missing or null. */
    private static String textAt(JsonNode json, String pointer) {
        JsonNode value = json.at(pointer);
        if (value.isMissingNode() || value.isNull()) return "";
        return value.asText();
    }

    void showSuccess(String message) {
        statusLine.setForeground(new Color(0, 110, 0));
        statusLine.setText(message);
    }

    void showError(String message) {
        statusLine.setForeground(new Color(170, 0, 0));
        statusLine.setText(message);
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
