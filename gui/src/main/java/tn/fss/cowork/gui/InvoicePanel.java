package tn.fss.cowork.gui;

import jakarta.xml.ws.WebServiceException;
import tn.fss.cowork.soapclient.BillingClient;
import tn.fss.cowork.soapclient.generated.BillingFault;
import tn.fss.cowork.soapclient.generated.BillingService;
import tn.fss.cowork.soapclient.generated.Invoice;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Calls the SOAP billing service directly through the generated proxy; SOAP Faults are shown to the user. */
public class InvoicePanel extends JPanel {

    private final JTextField number = new JTextField(16);
    private final JTextField email = new JTextField(22);
    private final JTextArea output = new JTextArea();

    public InvoicePanel() {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(row("Invoice number:", number, "Find invoice", () -> show(List.of(soap().getInvoice(number.getText())))));
        top.add(row("Member email:", email, "List member's invoices", () -> show(soap().listInvoicesByMember(email.getText()))));
        add(top, BorderLayout.NORTH);

        output.setEditable(false);
        output.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        add(new JScrollPane(output), BorderLayout.CENTER);
        add(new JLabel("SOAP endpoint: " + BillingClient.url()), BorderLayout.SOUTH);
    }

    interface SoapCall {
        void run() throws Exception;
    }

    private JPanel row(String label, JTextField field, String buttonText, SoapCall call) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel l = new JLabel(label);
        l.setLabelFor(field);
        JButton b = new JButton(buttonText);
        b.addActionListener(e -> {
            try {
                call.run();
            } catch (BillingFault fault) {
                fail("SOAP Fault " + fault.getFaultInfo().getCode() + ": " + fault.getFaultInfo().getMessage());
            } catch (WebServiceException down) {
                fail("SOAP service unreachable at " + BillingClient.url());
            } catch (Exception ex) {
                fail(ex.getMessage());
            }
        });
        p.add(l);
        p.add(field);
        p.add(b);
        return p;
    }

    private static BillingService soap() {
        return BillingClient.connect();
    }

    private void show(List<Invoice> invoices) {
        StringBuilder sb = new StringBuilder();
        if (invoices.isEmpty()) sb.append("No invoice found.");
        for (Invoice i : invoices) sb.append(format(i)).append("\n");
        output.setForeground(Color.BLACK);
        output.setText(sb.toString());
    }

    private void fail(String message) {
        output.setForeground(new Color(170, 0, 0));
        output.setText(message);
        JOptionPane.showMessageDialog(this, message, "Billing error", JOptionPane.ERROR_MESSAGE);
    }

    static String format(Invoice i) {
        return """
                Invoice      %s   (issued %s)
                Reservation  #%d
                Member       %s <%s>
                Space        %s
                Duration     %s h
                Subtotal     %10s TND
                Discount    -%10s TND
                VAT 19%%     +%10s TND
                TOTAL        %10s TND
                """.formatted(i.getNumber(), i.getIssuedAt(), i.getReservationId(), i.getMemberName(), i.getMemberEmail(),
                i.getSpaceName(), i.getHours(), i.getSubtotal(), i.getDiscount(), i.getVat(), i.getTotal());
    }
}
