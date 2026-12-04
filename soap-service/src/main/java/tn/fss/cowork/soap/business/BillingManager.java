package tn.fss.cowork.soap.business;

import tn.fss.cowork.soap.model.Invoice;
import tn.fss.cowork.soap.model.InvoiceRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/** Business layer: pricing rules and invoice storage. Knows nothing about SOAP. */
public class BillingManager {

    static final BigDecimal VAT_RATE = new BigDecimal("0.19"); // Tunisian standard VAT
    static final long MAX_HOURS = 24L * 31;

    // shortcut: invoices live in memory and are lost on restart; move to a database if billing must survive restarts
    private final Map<String, Invoice> invoices = new ConcurrentHashMap<>();
    private final AtomicInteger counter = new AtomicInteger();

    public Invoice createInvoice(InvoiceRequest r) {
        if (r == null || r.memberName == null || r.memberEmail == null || r.plan == null
                || r.spaceName == null || r.hourlyRate == null || r.start == null || r.end == null)
            throw new BillingException("MISSING_FIELD", "Every field of the request is required");
        if (r.hourlyRate.signum() <= 0)
            throw new BillingException("INVALID_RATE", "The hourly rate must be greater than 0");
        if (!r.end.isAfter(r.start))
            throw new BillingException("INVALID_PERIOD", "The end must be after the start");
        long minutes = Duration.between(r.start, r.end).toMinutes();
        if (minutes > MAX_HOURS * 60)
            throw new BillingException("INVALID_PERIOD", "A reservation cannot last more than " + MAX_HOURS + " hours");
        boolean alreadyBilled = invoices.values().stream().anyMatch(i -> i.reservationId == r.reservationId);
        if (alreadyBilled)
            throw new BillingException("ALREADY_INVOICED", "Reservation " + r.reservationId + " already has an invoice");

        Invoice inv = new Invoice();
        inv.number = String.format("INV-%d-%04d", r.start.getYear(), counter.incrementAndGet());
        inv.reservationId = r.reservationId;
        inv.memberName = r.memberName;
        inv.memberEmail = r.memberEmail;
        inv.spaceName = r.spaceName;
        inv.hours = BigDecimal.valueOf(minutes).divide(BigDecimal.valueOf(60), 2, RoundingMode.HALF_UP);
        inv.subtotal = money(r.hourlyRate.multiply(inv.hours));
        inv.discount = money(inv.subtotal.multiply(r.plan.discountRate));
        inv.vat = money(inv.subtotal.subtract(inv.discount).multiply(VAT_RATE));
        inv.total = inv.subtotal.subtract(inv.discount).add(inv.vat);
        inv.issuedAt = LocalDateTime.now().withNano(0);
        invoices.put(inv.number, inv);
        return inv;
    }

    public Invoice getInvoice(String number) {
        Invoice inv = number == null ? null : invoices.get(number.trim());
        if (inv == null) throw new BillingException("NOT_FOUND", "No invoice with number " + number);
        return inv;
    }

    public List<Invoice> invoicesOf(String memberEmail) {
        return invoices.values().stream()
                .filter(i -> i.memberEmail.equalsIgnoreCase(memberEmail == null ? "" : memberEmail.trim()))
                .sorted((a, b) -> a.number.compareTo(b.number))
                .toList();
    }

    /** Amounts in TND are kept to the millime (3 decimals). */
    private static BigDecimal money(BigDecimal v) {
        return v.setScale(3, RoundingMode.HALF_UP);
    }
}
