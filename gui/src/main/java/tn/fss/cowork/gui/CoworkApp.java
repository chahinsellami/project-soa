package tn.fss.cowork.gui;

import com.fasterxml.jackson.databind.JsonNode;
import tn.fss.cowork.gui.CrudPanel.Column;
import tn.fss.cowork.gui.CrudPanel.Field;

import javax.swing.*;
import java.util.List;

/**
 * The desktop application that replaces the console (part B3).
 *   Tabs 1 to 3 (Spaces, Members, Reservations) use the REST service.
 *   Tab 4 (Invoices) uses the SOAP service.
 *
 * Run it (with both services started):  mvnw -pl gui exec:java
 */
public class CoworkApp {

    public static void main(String[] args) {
        // Swing windows must be created on the Swing thread
        SwingUtilities.invokeLater(CoworkApp::createWindow);
    }

    static void createWindow() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());   // look like Windows
        } catch (Exception ignored) {
            // the default Java look is fine too
        }
        RestApi api = new RestApi();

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

        // ----- Tab 2: Members -----
        CrudPanel members = new CrudPanel(api, "/members",
                List.of(new Column("ID", "/id"),
                        new Column("Full name", "/fullName"),
                        new Column("Email", "/email"),
                        new Column("Phone", "/phone"),
                        new Column("Plan", "/plan")),
                List.of(new Field("Full name", "fullName", "/fullName", null),
                        new Field("Email", "email", "/email", null),
                        new Field("Phone (8 digits)", "phone", "/phone", null),
                        new Field("Plan", "plan", "/plan", new String[]{"PAY_AS_YOU_GO", "MONTHLY", "STUDENT"})));

        // ----- Tab 3: Reservations -----
        // The JSON of a reservation contains the whole member and space, so we can show their names
        CrudPanel reservations = new CrudPanel(api, "/reservations",
                List.of(new Column("ID", "/id"),
                        new Column("Member", "/member/fullName"),
                        new Column("Space", "/space/name"),
                        new Column("Start", "/start"),
                        new Column("End", "/end"),
                        new Column("People", "/attendees"),
                        new Column("Status", "/status"),
                        new Column("Invoice", "/invoiceNumber")),
                List.of(new Field("Member ID", "memberId", "/member/id", null),
                        new Field("Space ID", "spaceId", "/space/id", null),
                        new Field("Start (2026-12-20T09:00)", "start", "/start", null),
                        new Field("End (2026-12-20T11:00)", "end", "/end", null),
                        new Field("Attendees", "attendees", "/attendees", null),
                        new Field("Status (on update)", "status", "/status", new String[]{"CONFIRMED", "CANCELLED", "COMPLETED"})));

        // Extra button: asks the REST service to invoice the selected reservation (REST then calls SOAP)
        reservations.addRowAction("Create invoice (SOAP)", row -> {
            String id = row.path("id").asText();
            JsonNode invoice = api.post("/reservations/" + id + "/invoice", null);
            reservations.refresh();
            JOptionPane.showMessageDialog(reservations,
                    "Invoice " + invoice.path("number").asText() + " created\nTotal: " + invoice.path("total").asText() + " TND",
                    "Invoice created by the SOAP billing service", JOptionPane.INFORMATION_MESSAGE);
        });

        // ----- The window with its 4 tabs -----
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Spaces", spaces);
        tabs.addTab("Members", members);
        tabs.addTab("Reservations", reservations);
        tabs.addTab("Invoices (SOAP)", new InvoicePanel());

        JFrame window = new JFrame("Coworking Space Booking - Sfax");
        window.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        window.setContentPane(tabs);
        window.setSize(1150, 560);
        window.setLocationRelativeTo(null);   // center on the screen
        window.setVisible(true);

        // Load the data of the 3 REST tabs at start
        for (CrudPanel tab : List.of(spaces, members, reservations)) {
            try {
                tab.refresh();
            } catch (RestApi.ApiError error) {
                tab.showError(error.getMessage());
                break;   // if the server is down, one error dialog is enough
            }
        }
    }
}
