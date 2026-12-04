package tn.fss.cowork.soapclient;

import jakarta.xml.ws.BindingProvider;
import tn.fss.cowork.soapclient.generated.BillingFault;
import tn.fss.cowork.soapclient.generated.BillingService;
import tn.fss.cowork.soapclient.generated.BillingService_Service;
import tn.fss.cowork.soapclient.generated.Invoice;
import tn.fss.cowork.soapclient.generated.InvoiceRequest;
import tn.fss.cowork.soapclient.generated.Plan;

import java.math.BigDecimal;

/**
 * Consumes the SOAP service through the proxy that wsimport generated from the WSDL.
 * Run (with the service started): mvn -pl soap-client exec:java
 */
public class BillingClient {

    /** Service address; override with -Dbilling.url=... or BILLING_URL. */
    public static String url() {
        return System.getProperty("billing.url", System.getenv().getOrDefault("BILLING_URL", "http://localhost:8081/billing"));
    }

    /** Builds the proxy from the WSDL bundled in this jar, so no network call is needed to create it. */
    public static BillingService connect() {
        BillingService port = new BillingService_Service(BillingClient.class.getResource("/wsdl/billing.wsdl")).getBillingPort();
        ((BindingProvider) port).getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, url());
        return port;
    }

    public static void main(String[] args) throws Exception {
        BillingService billing = connect();

        InvoiceRequest r = new InvoiceRequest();
        r.setReservationId(System.currentTimeMillis() % 100000); // unique id so the demo can be run again
        r.setMemberName("Youssef Trabelsi");
        r.setMemberEmail("youssef.trabelsi@example.tn");
        r.setPlan(Plan.STUDENT);
        r.setSpaceName("Meeting Room Olive");
        r.setHourlyRate(new BigDecimal("25.000"));
        r.setStart("2026-12-10T09:00");
        r.setEnd("2026-12-10T11:30");

        Invoice inv = billing.createInvoice(r);
        System.out.println("createInvoice -> " + describe(inv));
        System.out.println("getInvoice    -> " + describe(billing.getInvoice(inv.getNumber())));
        System.out.println("listInvoicesByMember -> " + billing.listInvoicesByMember("youssef.trabelsi@example.tn").size() + " invoice(s)");

        try {
            billing.getInvoice("INV-0000-0000");
        } catch (BillingFault fault) {
            System.out.println("SOAP Fault received: code=" + fault.getFaultInfo().getCode()
                    + ", message=" + fault.getFaultInfo().getMessage());
        }
    }

    public static String describe(Invoice i) {
        return i.getNumber() + " | " + i.getMemberName() + " | " + i.getSpaceName() + " | " + i.getHours() + " h | subtotal "
                + i.getSubtotal() + " - discount " + i.getDiscount() + " + VAT " + i.getVat() + " = " + i.getTotal() + " TND";
    }
}
