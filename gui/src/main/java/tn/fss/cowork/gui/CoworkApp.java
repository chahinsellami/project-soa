package tn.fss.cowork.gui;

import com.fasterxml.jackson.databind.JsonNode;
import com.formdev.flatlaf.FlatLightLaf;
import tn.fss.cowork.gui.CrudPanel.Column;
import tn.fss.cowork.gui.CrudPanel.Field;
import tn.fss.cowork.soapclient.SoapClient;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * The desktop application that replaces the console (part B3).
 *   Tabs 1 and 2 (Spaces, Reservations) use the REST service.
 *   Tab 3 (Invoices) uses the SOAP service.
 *
 * Run it (with both services started):  mvnw -pl gui exec:java
 */
public class CoworkApp {

    // The colours of the app, used by all tabs
    static final Color BLUE = new Color(0x2563EB);     // main actions (Add, Find)
    static final Color RED = new Color(0xDC2626);      // Delete, errors
    static final Color GREEN = new Color(0x16A34A);    // Create invoice
    static final Color DARK = new Color(0x0F172A);     // header bar
    static final Color BORDER = new Color(0xE2E8F0);   // light grey lines around cards

    public static void main(String[] args) {
        // Swing windows must be created on the Swing thread
        SwingUtilities.invokeLater(CoworkApp::createWindow);
    }

    static void createWindow() {
        setUpTheme();
        RestClient api = new RestClient();

        // ----- Tab 1: Spaces -----
        CrudPanel spaces = new CrudPanel(api, "/spaces",
                List.of(new Column("ID", "/id"),
                        new Column("Name", "/name"),
                        new Column("Kind", "/kind"),
                        new Column("Capacity", "/capacity"),
                        new Column("Rate (TND/h)", "/hourlyRate")),
                List.of(new Field("Name", "name", "/name", null),
                        new Field("Kind", "kind", "/kind", new String[]{"DESK", "MEETING_ROOM", "PRIVATE_OFFICE", "EVENT_HALL"}),
                        new Field("Capacity (1-100)", "capacity", "/capacity", null),
                        new Field("Hourly rate (TND)", "hourlyRate", "/hourlyRate", null)));

        // ----- Tab 2: Reservations -----
        CrudPanel reservations = new CrudPanel(api, "/reservations",
                List.of(new Column("ID", "/id"),
                        new Column("Member", "/memberName"),
                        new Column("Email", "/memberEmail"),
                        new Column("Plan", "/plan"),
                        new Column("Space ID", "/spaceId"),
                        new Column("Start", "/start"),
                        new Column("End", "/end"),
                        new Column("People", "/attendees"),
                        new Column("Invoice", "/invoiceNumber")),
                List.of(new Field("Member name", "memberName", "/memberName", null),
                        new Field("Member email", "memberEmail", "/memberEmail", null),
                        new Field("Plan", "plan", "/plan", new String[]{"PAY_AS_YOU_GO", "MONTHLY", "STUDENT"}),
                        new Field("Space ID", "spaceId", "/spaceId", null),
                        new Field("Start (2026-12-20T09:00)", "start", "/start", null),
                        new Field("End (2026-12-20T11:00)", "end", "/end", null),
                        new Field("Attendees", "attendees", "/attendees", null)));

        // Extra button: asks the REST service to invoice the selected reservation (REST then calls SOAP)
        JButton invoiceButton = reservations.addButton("Create invoice (SOAP)", () -> {
            String id = reservations.requireSelectedRow().path("id").asText();
            JsonNode invoice = api.post("/reservations/" + id + "/invoice", null);
            reservations.refresh();
            JOptionPane.showMessageDialog(reservations,
                    "Invoice " + invoice.path("number").asText() + " created\nTotal: " + invoice.path("total").asText() + " TND",
                    "Invoice created by the SOAP billing service", JOptionPane.INFORMATION_MESSAGE);
        });
        colorButton(invoiceButton, GREEN);

        // ----- The window with its 3 tabs -----
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Spaces", spaces);
        tabs.addTab("Reservations", reservations);
        tabs.addTab("Invoices (SOAP)", new InvoicePanel());

        // ----- The window: a dark header bar on top, the tabs below -----
        JPanel content = new JPanel(new BorderLayout());
        content.add(createHeader(api), BorderLayout.NORTH);
        content.add(tabs, BorderLayout.CENTER);

        JFrame window = new JFrame("Coworking Space Booking - Sfax");
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        window.setContentPane(content);
        window.setSize(1300, 800);
        window.setLocationRelativeTo(null);   // center on the screen
        window.setVisible(true);

        // Load the data of the 2 REST tabs at start
        for (CrudPanel tab : List.of(spaces, reservations)) {
            try {
                tab.refresh();
            } catch (RestClient.ApiError error) {
                tab.showError(error.getMessage());
                break;   // if the server is down, one error dialog is enough
            }
        }
    }

    /** Turns on FlatLaf (a modern flat look) and sets a few sizes and colours for every component. */
    static void setUpTheme() {
        UIManager.put("defaultFont", new Font("Segoe UI", Font.PLAIN, 14));
        UIManager.put("Component.accentColor", BLUE);          // focus rings, selected tab line
        UIManager.put("Component.arc", 10);                    // rounded text fields and combo boxes
        UIManager.put("Button.arc", 10);                       // rounded buttons
        UIManager.put("TextComponent.arc", 10);
        UIManager.put("Table.rowHeight", 30);
        UIManager.put("Table.showHorizontalLines", true);
        UIManager.put("Table.alternateRowColor", new Color(0xF8FAFC));   // striped rows
        UIManager.put("Table.selectionBackground", new Color(0xDBEAFE));
        UIManager.put("Table.selectionInactiveBackground", new Color(0xDBEAFE));   // stays blue when the table loses focus
        UIManager.put("Table.selectionForeground", DARK);
        UIManager.put("Table.selectionInactiveForeground", DARK);
        UIManager.put("TableHeader.height", 34);
        UIManager.put("TabbedPane.tabHeight", 42);
        UIManager.put("TabbedPane.underlineColor", BLUE);
        UIManager.put("TabbedPane.tabSelectionHeight", 3);
        FlatLightLaf.setup();
    }

    /** The dark bar at the top: the app name and the addresses of the two services. */
    static JPanel createHeader(RestClient api) {
        JLabel title = new JLabel("Coworking Space Booking");
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("REST service: " + api.baseUrl() + "     SOAP service: " + SoapClient.url());
        subtitle.setForeground(new Color(0x94A3B8));

        JPanel header = new JPanel(new GridLayout(2, 1));
        header.setBackground(DARK);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        header.add(title);
        header.add(subtitle);
        return header;
    }

    /** Gives a button a coloured background with white text (FlatLaf "style" property). */
    static void colorButton(JButton button, Color color) {
        String hex = String.format("#%06x", color.getRGB() & 0xFFFFFF);
        button.putClientProperty("FlatLaf.style", "background:" + hex + "; foreground:#ffffff; borderWidth:0; font:bold");
    }
}
