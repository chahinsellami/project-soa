package tn.fss.cowork.soap;

import org.junit.jupiter.api.Test;
import tn.fss.cowork.soap.business.BillingException;
import tn.fss.cowork.soap.business.BillingManager;
import tn.fss.cowork.soap.model.Invoice;
import tn.fss.cowork.soap.model.InvoiceRequest;
import tn.fss.cowork.soap.model.Plan;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** Automatic checks for the billing rules (run with: mvnw test). */
class BillingManagerTest {

    final BillingManager manager = new BillingManager();

    static InvoiceRequest request(long id, Plan plan, String start, String end) {
        InvoiceRequest r = new InvoiceRequest();
        r.reservationId = id;
        r.memberName = "Youssef";
        r.memberEmail = "y@example.tn";
        r.plan = plan;
        r.spaceName = "Meeting Room";
        r.hourlyRate = new BigDecimal("25.000");
        r.start = LocalDateTime.parse(start);
        r.end = LocalDateTime.parse(end);
        return r;
    }

    @Test
    void studentGets30PercentOffThenVat() {
        // 2h30 x 25 = 62.500 ; -30% = 43.750 ; VAT 19% = 8.313 ; total 52.063
        Invoice inv = manager.createInvoice(request(1, Plan.STUDENT, "2026-12-10T09:00", "2026-12-10T11:30"));
        assertEquals(new BigDecimal("2.50"), inv.hours);
        assertEquals(new BigDecimal("62.500"), inv.subtotal);
        assertEquals(new BigDecimal("18.750"), inv.discount);
        assertEquals(new BigDecimal("8.313"), inv.vat);
        assertEquals(new BigDecimal("52.063"), inv.total);
        assertSame(inv, manager.getInvoice(inv.number));
    }

    @Test
    void rejectsBadRequests() {
        assertEquals("INVALID_PERIOD", assertThrows(BillingException.class, () ->
                manager.createInvoice(request(2, Plan.MONTHLY, "2026-12-10T11:00", "2026-12-10T09:00"))).code);
        manager.createInvoice(request(3, Plan.MONTHLY, "2026-12-10T09:00", "2026-12-10T10:00"));
        assertEquals("ALREADY_INVOICED", assertThrows(BillingException.class, () ->
                manager.createInvoice(request(3, Plan.MONTHLY, "2026-12-10T09:00", "2026-12-10T10:00"))).code);
        assertEquals("NOT_FOUND", assertThrows(BillingException.class, () -> manager.getInvoice("INV-0")).code);
    }
}
