package tn.fss.cowork.gui;

import com.fasterxml.jackson.databind.JsonNode;
import tn.fss.cowork.gui.CrudPanel.Column;
import tn.fss.cowork.gui.CrudPanel.Field;

import javax.swing.*;
import java.util.List;

/**
 * Desktop client that replaces the console. Tabs 1-3 use the REST service, tab 4 the SOAP service.
 * Run (with both services started): mvn -pl gui exec:java
 */
public class CoworkApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(CoworkApp::show);
    }

    static void show() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // default look and feel is fine
        }
        RestApi api = new RestApi();

        CrudPanel spaces = new CrudPanel(api, "/spaces",
                List.of(new Column("ID", "/id"), new Column("Name", "/name"), new Column("Kind", "/kind"),
                        new Column("Capacity", "/capacity"), new Column("Rate (TND/h)", "/hourlyRate")),
                List.of(Field.text("name", "Name"),
                        Field.choice("kind", "Kind", "DESK", "MEETING_ROOM", "PRIVATE_OFFICE", "EVENT_HALL"),
                        Field.number("capacity", "Capacity (1-100)", "/capacity"),
                        Field.number("hourlyRate", "Hourly rate (TND)", "/hourlyRate")));

        CrudPanel members = new CrudPanel(api, "/members",
                List.of(new Column("ID", "/id"), new Column("Full name", "/fullName"), new Column("Email", "/email"),
                        new Column("Phone", "/phone"), new Column("Plan", "/plan")),
                List.of(Field.text("fullName", "Full name"), Field.text("email", "Email"),
                        Field.text("phone", "Phone (8 digits)"),
                        Field.choice("plan", "Plan", "PAY_AS_YOU_GO", "MONTHLY", "STUDENT")));

        CrudPanel reservations = new CrudPanel(api, "/reservations",
                List.of(new Column("ID", "/id"), new Column("Member", "/member/fullName"), new Column("Space", "/space/name"),
                        new Column("Start", "/start"), new Column("End", "/end"), new Column("People", "/attendees"),
                        new Column("Status", "/status"), new Column("Invoice", "/invoiceNumber")),
                List.of(Field.number("memberId", "Member ID", "/member/id"),
                        Field.number("spaceId", "Space ID", "/space/id"),
                        new Field("start", "Start (2026-12-20T09:00)", "/start", null, false),
                        new Field("end", "End (2026-12-20T11:00)", "/end", null, false),
                        Field.number("attendees", "Attendees", "/attendees"),
                        Field.choice("status", "Status (on update)", "CONFIRMED", "CANCELLED", "COMPLETED")));
        reservations.addRowAction("Create invoice (SOAP)", row -> {
            JsonNode invoice = api.post("/reservations/" + row.path("id").asText() + "/invoice", null);
            reservations.refresh();
            JOptionPane.showMessageDialog(reservations,
                    "Invoice " + invoice.path("number").asText() + " created\nTotal: " + invoice.path("total").asText() + " TND",
                    "Invoice created by the SOAP billing service", JOptionPane.INFORMATION_MESSAGE);
        });

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Spaces", spaces);
        tabs.addTab("Members", members);
        tabs.addTab("Reservations", reservations);
        tabs.addTab("Invoices (SOAP)", new InvoicePanel());

        JFrame frame = new JFrame("Coworking Space Booking - Sfax");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setContentPane(tabs);
        frame.setSize(1150, 560);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        for (CrudPanel p : List.of(spaces, members, reservations)) {
            try {
                p.refresh();
            } catch (RestApi.ApiError e) {
                p.error(e.getMessage());
                break; // one dialog is enough if the server is down
            }
        }
    }
}
