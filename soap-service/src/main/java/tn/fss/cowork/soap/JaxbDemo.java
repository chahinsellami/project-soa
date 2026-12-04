package tn.fss.cowork.soap;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import tn.fss.cowork.soap.business.BillingManager;
import tn.fss.cowork.soap.model.Invoice;
import tn.fss.cowork.soap.model.InvoiceRequest;
import tn.fss.cowork.soap.model.Plan;

import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Shows JAXB alone: an Invoice object becomes XML (marshal) and back (unmarshal). */
public class JaxbDemo {
    public static void main(String[] args) throws Exception {
        InvoiceRequest r = new InvoiceRequest();
        r.reservationId = 1;
        r.memberName = "Amira Ben Salah";
        r.memberEmail = "amira.bensalah@example.tn";
        r.plan = Plan.MONTHLY;
        r.spaceName = "Meeting Room Olive";
        r.hourlyRate = new BigDecimal("25.000");
        r.start = LocalDateTime.parse("2026-12-10T09:00");
        r.end = LocalDateTime.parse("2026-12-10T11:00");
        Invoice invoice = new BillingManager().createInvoice(r);

        JAXBContext ctx = JAXBContext.newInstance(Invoice.class);
        Marshaller m = ctx.createMarshaller();
        m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
        StringWriter xml = new StringWriter();
        m.marshal(invoice, xml);
        System.out.println("Marshalled invoice:\n" + xml);

        Invoice back = (Invoice) ctx.createUnmarshaller().unmarshal(new StringReader(xml.toString()));
        System.out.println("Unmarshalled back: " + back.number + " total = " + back.total + " TND");
    }
}
