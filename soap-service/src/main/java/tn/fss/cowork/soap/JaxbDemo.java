package tn.fss.cowork.soap;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import tn.fss.cowork.soap.business.BillingManager;
import tn.fss.cowork.soap.model.Invoice;
import tn.fss.cowork.soap.model.InvoiceRequest;
import tn.fss.cowork.soap.model.Plan;

import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * JAXB on its own, outside SOAP: an Invoice object becomes XML, then becomes an object again.
 * (SOAP does exactly this behind the scenes for every message.)
 *
 * Run it with:  mvnw -pl soap-service exec:java -Dexec.mainClass=tn.fss.cowork.soap.JaxbDemo
 */
public class JaxbDemo {
    public static void main(String[] args) throws Exception {
        // 1. Create an invoice with the business layer
        InvoiceRequest request = new InvoiceRequest();
        request.reservationId = 1;
        request.memberName = "Amira Ben Salah";
        request.memberEmail = "amira.bensalah@example.tn";
        request.plan = Plan.MONTHLY;
        request.spaceName = "Meeting Room Olive";
        request.hourlyRate = new BigDecimal("25.000");
        request.start = LocalDateTime.parse("2026-12-10T09:00");
        request.end = LocalDateTime.parse("2026-12-10T11:00");
        Invoice invoice = new BillingManager().createInvoice(request);

        JAXBContext context = JAXBContext.newInstance(Invoice.class);

        // 2. Marshal: Java object -> XML text
        Marshaller marshaller = context.createMarshaller();
        marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);   // indent the XML
        StringWriter xml = new StringWriter();
        marshaller.marshal(invoice, xml);
        System.out.println("Marshalled invoice:");
        System.out.println(xml);

        // 3. Unmarshal: XML text -> Java object
        Unmarshaller unmarshaller = context.createUnmarshaller();
        Invoice back = (Invoice) unmarshaller.unmarshal(new StringReader(xml.toString()));
        System.out.println("Unmarshalled back: " + back.number + " total = " + back.total + " TND");
    }
}
