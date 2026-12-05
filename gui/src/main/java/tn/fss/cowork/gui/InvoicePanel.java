package tn.fss.cowork.gui;

import com.formdev.flatlaf.ui.FlatLineBorder;
import jakarta.xml.ws.WebServiceException;
import tn.fss.cowork.soapclient.SoapClient;
import tn.fss.cowork.soapclient.generated.BillingFault;
import tn.fss.cowork.soapclient.generated.Invoice;

import javax.swing.*;
import java.awt.*;

/**
 * The "Invoices" tab: calls the SOAP billing service DIRECTLY, through the generated proxy
 * (the same SoapClient as the console demo). SOAP Faults are shown to the user.
 */
public class InvoicePanel extends JPanel {

    private final JTextField numberField = new JTextField(16);
    private final JTextArea output = new JTextArea();

    public InvoicePanel() {
        super(new BorderLayout(16, 16));
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        // Top: label + text field + button
        JLabel label = new JLabel("Invoice number:");
        label.setFont(label.getFont().deriveFont(Font.BOLD));
        label.setLabelFor(numberField);
        numberField.putClientProperty("JTextField.placeholderText", "INV-2026-0001");   // grey example text
        numberField.addActionListener(event -> findInvoice());   // Enter also searches
        JButton find = new JButton("Find invoice");
        CoworkApp.colorButton(find, CoworkApp.BLUE);
        find.addActionListener(event -> findInvoice());
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        top.add(label);
        top.add(numberField);
        top.add(find);
        add(top, BorderLayout.NORTH);

        // Middle: the result
        output.setEditable(false);
        output.setFont(new Font("Consolas", Font.PLAIN, 15));
        output.setBackground(Color.WHITE);   // looks like a printed receipt
        output.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));
        output.setText("Type an invoice number and press Enter.\nThe answer comes from the SOAP billing service (getInvoice).");
        JScrollPane outputScroll = new JScrollPane(output);
        outputScroll.setBorder(new FlatLineBorder(new Insets(1, 1, 1, 1), CoworkApp.BORDER, 1, 12));
        add(outputScroll, BorderLayout.CENTER);
    }

    /** SOAP call getInvoice, then show the invoice or the error. */
    private void findInvoice() {
        try {
            Invoice i = SoapClient.connect().getInvoice(numberField.getText().trim());
            output.setForeground(UIManager.getColor("TextArea.foreground"));
            output.setText("Invoice      " + i.getNumber() + "   (issued " + i.getIssuedAt() + ")\n"
                    + "Reservation  #" + i.getReservationId() + "\n"
                    + "Member       " + i.getMemberName() + " <" + i.getMemberEmail() + ">\n"
                    + "Space        " + i.getSpaceName() + "\n"
                    + "Duration     " + i.getHours() + " h\n"
                    + "Subtotal     " + i.getSubtotal() + " TND\n"
                    + "Discount   - " + i.getDiscount() + " TND\n"
                    + "VAT 19%    + " + i.getVat() + " TND\n"
                    + "TOTAL        " + i.getTotal() + " TND\n");
        } catch (BillingFault fault) {
            // the server answered with a SOAP Fault (e.g. NOT_FOUND)
            showError("SOAP Fault " + fault.getFaultInfo().getCode() + ": " + fault.getFaultInfo().getMessage());
        } catch (WebServiceException down) {
            // the SOAP service is not running
            showError("SOAP service unreachable at " + SoapClient.url());
        }
    }

    private void showError(String message) {
        output.setForeground(CoworkApp.RED);
        output.setText(message);
        JOptionPane.showMessageDialog(this, message, "Billing error", JOptionPane.ERROR_MESSAGE);
    }
}
