package tn.fss.cowork.gui;

import jakarta.xml.ws.WebServiceException;
import tn.fss.cowork.soapclient.BillingClient;
import tn.fss.cowork.soapclient.generated.BillingFault;
import tn.fss.cowork.soapclient.generated.Invoice;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Tab 4 of the app: calls the SOAP billing service DIRECTLY, through the generated proxy
 * (the same BillingClient as the console demo). SOAP Faults are shown to the user.
 */
public class InvoicePanel extends JPanel {

    private final JTextField invoiceNumberField = new JTextField(16);
    private final JTextField emailField = new JTextField(22);
    private final JTextArea output = new JTextArea();

    /** A SOAP call made by a button. */
    private interface SoapCall {
        void run() throws Exception;
    }

    public InvoicePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Two rows at the top: a text field + a button each
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(makeRow("Invoice number:", invoiceNumberField, "Find invoice", () -> {
            Invoice invoice = BillingClient.connect().getInvoice(invoiceNumberField.getText());   // SOAP getInvoice
            showInvoices(List.of(invoice));
        }));
        top.add(makeRow("Member email:", emailField, "List member's invoices", () -> {
            List<Invoice> invoices = BillingClient.connect().listInvoicesByMember(emailField.getText());   // SOAP listInvoicesByMember
            showInvoices(invoices);
        }));
        add(top, BorderLayout.NORTH);

        // The result area in the middle
        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(output), BorderLayout.CENTER);

        add(new JLabel("SOAP endpoint: " + BillingClient.url()), BorderLayout.SOUTH);
    }

    /** One row: label, text field, button. The button runs the SOAP call and shows any error. */
    private JPanel makeRow(String labelText, JTextField field, String buttonText, SoapCall call) {
        JLabel label = new JLabel(labelText);
        label.setLabelFor(field);
        JButton button = new JButton(buttonText);
        button.addActionListener(event -> {
            try {
                call.run();
            } catch (BillingFault fault) {
                // the server answered with a SOAP Fault (e.g. NOT_FOUND)
                showError("SOAP Fault " + fault.getFaultInfo().getCode() + ": " + fault.getFaultInfo().getMessage());
            } catch (WebServiceException down) {
                // the SOAP service is not running
                showError("SOAP service unreachable at " + BillingClient.url());
            } catch (Exception other) {
                showError(other.getMessage());
            }
        });

        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.add(label);
        row.add(field);
        row.add(button);
        return row;
    }

    private void showInvoices(List<Invoice> invoices) {
        StringBuilder text = new StringBuilder();
        if (invoices.isEmpty()) {
            text.append("No invoice found.");
        }
        for (Invoice invoice : invoices) {
            text.append(format(invoice)).append("\n");
        }
        output.setForeground(Color.BLACK);
        output.setText(text.toString());
    }

    private void showError(String message) {
        output.setForeground(new Color(170, 0, 0));
        output.setText(message);
        JOptionPane.showMessageDialog(this, message, "Billing error", JOptionPane.ERROR_MESSAGE);
    }

    /** An invoice as a small text receipt. */
    static String format(Invoice i) {
        return "Invoice      " + i.getNumber() + "   (issued " + i.getIssuedAt() + ")\n"
                + "Reservation  #" + i.getReservationId() + "\n"
                + "Member       " + i.getMemberName() + " <" + i.getMemberEmail() + ">\n"
                + "Space        " + i.getSpaceName() + "\n"
                + "Duration     " + i.getHours() + " h\n"
                + "Subtotal     " + i.getSubtotal() + " TND\n"
                + "Discount   - " + i.getDiscount() + " TND\n"
                + "VAT 19%    + " + i.getVat() + " TND\n"
                + "TOTAL        " + i.getTotal() + " TND\n";
    }
}
