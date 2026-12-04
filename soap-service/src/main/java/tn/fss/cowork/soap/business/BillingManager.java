package tn.fss.cowork.soap.business;

import tn.fss.cowork.soap.model.Invoice;
import tn.fss.cowork.soap.model.InvoiceRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * BUSINESS LAYER - The billing rules. Plain Java: no SOAP code here.
 *
 * Price rule:
 *   subtotal = hourly rate x hours
 *   discount = subtotal x plan discount (student 30%, monthly 15%)
 *   vat      = (subtotal - discount) x 19%
 *   total    = subtotal - discount + vat
 */
public class BillingManager {

    static final BigDecimal VAT_RATE = new BigDecimal("0.19");   // Tunisian VAT
    static final long MAX_HOURS = 24 * 31;                         // one month at most

    // The invoices, found by their number.
    // shortcut: kept in memory, so they are lost when the service restarts; use a database to keep them
    private final Map<String, Invoice> invoices = new HashMap<>();
    private int counter = 0;   // used to build invoice numbers

    /** Checks the request, computes the amounts and stores the new invoice. */
    public synchronized Invoice createInvoice(InvoiceRequest r) {
        // 1. Check the request
        if (r == null || r.memberName == null || r.memberEmail == null || r.plan == null
                || r.spaceName == null || r.hourlyRate == null || r.start == null || r.end == null) {
            throw new BillingException("MISSING_FIELD", "Every field of the request is required");
        }
        if (r.hourlyRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BillingException("INVALID_RATE", "The hourly rate must be greater than 0");
        }
        if (!r.end.isAfter(r.start)) {
            throw new BillingException("INVALID_PERIOD", "The end must be after the start");
        }
        long minutes = Duration.between(r.start, r.end).toMinutes();
        if (minutes > MAX_HOURS * 60) {
            throw new BillingException("INVALID_PERIOD", "A reservation cannot last more than " + MAX_HOURS + " hours");
        }
        for (Invoice existing : invoices.values()) {
            if (existing.reservationId == r.reservationId) {
                throw new BillingException("ALREADY_INVOICED", "Reservation " + r.reservationId + " already has an invoice");
            }
        }

        // 2. Compute the amounts
        BigDecimal hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        BigDecimal subtotal = money(r.hourlyRate.multiply(hours));
        BigDecimal discount = money(subtotal.multiply(r.plan.discountRate));
        BigDecimal vat = money(subtotal.subtract(discount).multiply(VAT_RATE));
        BigDecimal total = subtotal.subtract(discount).add(vat);

        // 3. Build the invoice
        counter++;
        Invoice invoice = new Invoice();
        invoice.number = "INV-" + r.start.getYear() + "-" + String.format("%04d", counter);   // INV-2026-0001
        invoice.reservationId = r.reservationId;
        invoice.memberName = r.memberName;
        invoice.memberEmail = r.memberEmail;
        invoice.spaceName = r.spaceName;
        invoice.hours = hours;
        invoice.subtotal = subtotal;
        invoice.discount = discount;
        invoice.vat = vat;
        invoice.total = total;
        invoice.issuedAt = LocalDateTime.now().withNano(0);

        // 4. Store it
        invoices.put(invoice.number, invoice);
        return invoice;
    }

    /** Finds one invoice by its number, or throws NOT_FOUND. */
    public synchronized Invoice getInvoice(String number) {
        Invoice invoice = null;
        if (number != null) {
            invoice = invoices.get(number.trim());
        }
        if (invoice == null) {
            throw new BillingException("NOT_FOUND", "No invoice with number " + number);
        }
        return invoice;
    }

    /** All invoices of one member (found by email, upper/lower case ignored). */
    public synchronized List<Invoice> invoicesOf(String memberEmail) {
        List<Invoice> result = new ArrayList<>();
        if (memberEmail == null) return result;
        for (Invoice invoice : invoices.values()) {
            if (invoice.memberEmail.equalsIgnoreCase(memberEmail.trim())) {
                result.add(invoice);
            }
        }
        return result;
    }

    /** Rounds an amount to the millime (3 decimals), the smallest unit of the Tunisian dinar. */
    private static BigDecimal money(BigDecimal value) {
        return value.setScale(3, RoundingMode.HALF_UP);
    }
}
