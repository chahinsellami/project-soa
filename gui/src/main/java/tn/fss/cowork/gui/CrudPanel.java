package tn.fss.cowork.gui;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import com.formdev.flatlaf.ui.FlatLineBorder;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * One tab of the app (Spaces or Reservations).
 *
 *   +-------------------------------+--------------+
 *   |  table of items (from REST)   |  "Details"   |
 *   |                               |  form fields |
 *   +-------------------------------+--------------+
 *   | Refresh  Add  Update  Delete                 |
 *   +----------------------------------------------+
 *
 * The same class is used for both tabs: each tab only says which columns and which fields it has.
 * Every button sends one HTTP request to the REST service (see RestClient).
 */
public class CrudPanel extends JPanel {

    /**
     * A column of the table.
     * title    = the header shown, e.g. "Member"
     * readFrom = where to read the value in the JSON of a row, e.g. "/memberName"
     *            (this is a "JSON pointer": /memberName means json.memberName)
     */
    public record Column(String title, String readFrom) {}

    /**
     * A field of the form.
     * label    = the text shown next to the field
     * jsonKey  = the name sent to the server, e.g. "spaceId"
     * readFrom = where to read its value when a row is selected, e.g. "/spaceId"
     * choices  = a list for a drop-down box, or null for a normal text field
     */
    public record Field(String label, String jsonKey, String readFrom, String[] choices) {}

    /** What a button does. It may throw an error: the error message is then shown to the user. */
    public interface ButtonAction {
        void run() throws Exception;
    }

    private final RestClient api;
    private final String path;                                  // e.g. "/spaces"
    private final List<Column> columns;
    private final List<Field> fields;
    private final List<JComponent> inputs = new ArrayList<>();  // one text field or combo box per Field
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
    private List<JsonNode> rows = new ArrayList<>();            // the JSON of each table row

    public CrudPanel(RestClient api, String path, List<Column> columns, List<Field> fields) {
        super(new BorderLayout(16, 16));
        this.api = api;
        this.path = path;
        this.columns = columns;
        this.fields = fields;
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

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
                fillForm();
            }
        });
        table.getTableHeader().setFont(table.getTableHeader().getFont().deriveFont(Font.BOLD));
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), CoworkApp.BORDER, 1, 12));
        add(tableScroll, BorderLayout.CENTER);

        // ----- The form (right): a card with a title, then each label above its field -----
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));   // one component under the other
        JLabel formTitle = new JLabel("Details");
        formTitle.setFont(formTitle.getFont().deriveFont(Font.BOLD, 17f));
        JLabel hint = new JLabel("Click a row to edit it");
        hint.setForeground(Color.GRAY);
        addToForm(form, formTitle, 2);
        addToForm(form, hint, 14);
        for (Field field : fields) {
            JLabel label = new JLabel(field.label());
            label.setFont(label.getFont().deriveFont(Font.BOLD, 12f));
            JComponent input;
            if (field.choices() != null) {
                input = new JComboBox<>(field.choices());
            } else {
                input = new JTextField(16);
            }
            label.setLabelFor(input);   // screen readers read the label with the field
            addToForm(form, label, 4);
            addToForm(form, input, 12);
            inputs.add(input);
        }
        JPanel right = new JPanel(new BorderLayout());
        right.setBorder(new FlatLineBorder(new Insets(16, 16, 16, 16), CoworkApp.BORDER, 1, 12));
        right.add(form, BorderLayout.NORTH);
        right.setPreferredSize(new Dimension(300, right.getPreferredSize().height));   // fixed width, natural height
        JScrollPane formScroll = new JScrollPane(right);   // scrolls if the window is too small for all fields
        formScroll.setBorder(null);
        formScroll.getVerticalScrollBar().setUnitIncrement(16);
        add(formScroll, BorderLayout.EAST);

        // ----- The buttons (bottom) -----
        addButton("Refresh", this::refresh);
        CoworkApp.colorButton(addButton("Add", this::addItem), CoworkApp.BLUE);
        addButton("Update", this::updateItem);
        CoworkApp.colorButton(addButton("Delete", this::deleteItem), CoworkApp.RED);
        ((FlowLayout) buttons.getLayout()).setHgap(10);
        add(buttons, BorderLayout.SOUTH);
    }

    /** Adds a component to the form, left-aligned, with some empty space below it. */
    private static void addToForm(JPanel form, JComponent component, int spaceBelow) {
        component.setAlignmentX(LEFT_ALIGNMENT);
        form.add(component);
        form.add(Box.createVerticalStrut(spaceBelow));
    }

    /** READ: GET /spaces, then show every item in the table. */
    public void refresh() throws RestClient.ApiError {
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
    }

    /** CREATE: POST /spaces with the form as JSON. */
    private void addItem() throws RestClient.ApiError {
        api.post(path, formToJson());
        refresh();
    }

    /** UPDATE: PUT /spaces/{id} with the form as JSON. */
    private void updateItem() throws RestClient.ApiError {
        String id = requireSelectedRow().path("id").asText();
        api.put(path + "/" + id, formToJson());
        refresh();
    }

    /** DELETE: DELETE /spaces/{id} */
    private void deleteItem() throws RestClient.ApiError {
        String id = requireSelectedRow().path("id").asText();
        api.delete(path + "/" + id);
        refresh();
    }

    /** Creates a button. If its action fails, the error message is shown in a dialog. */
    // shortcut: the request runs on the Swing thread, fine with a local server; use SwingWorker for a slow remote one
    public JButton addButton(String label, ButtonAction action) {
        JButton button = new JButton(label);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(event -> {
            try {
                action.run();
            } catch (Exception error) {
                showError(error.getMessage());
            }
        });
        buttons.add(button);
        return button;   // returned so the caller can colour it
    }

    /** The JSON of the selected row, or an error if no row is selected. */
    public JsonNode requireSelectedRow() throws RestClient.ApiError {
        int index = table.getSelectedRow();
        if (index < 0) {
            throw new RestClient.ApiError("Select a row in the table first");
        }
        return rows.get(index);
    }

    /** Copies the values of the selected row into the form. */
    @SuppressWarnings("unchecked")
    private void fillForm() {
        int index = table.getSelectedRow();
        if (index < 0) return;   // nothing selected (e.g. the table was just reloaded)
        JsonNode row = rows.get(index);
        for (int i = 0; i < fields.size(); i++) {
            String value = textAt(row, fields.get(i).readFrom());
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
        ObjectNode json = RestClient.JSON.createObjectNode();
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

    /** Reads a value in the JSON with a pointer like "/memberName"; "" if it is missing or null. */
    private static String textAt(JsonNode json, String pointer) {
        JsonNode value = json.at(pointer);
        if (value.isMissingNode() || value.isNull()) return "";
        return value.asText();
    }

    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
