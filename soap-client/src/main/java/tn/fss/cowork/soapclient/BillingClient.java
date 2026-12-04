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
 * CONSUMING the SOAP service (step 4 of the web service lifecycle).
 *
 * All classes in the "generated" package are written by the wsimport tool, from the WSDL file
 * saved in src/main/resources/wsdl. They are the PROXY (also called stub): we call normal Java
 * methods, and the proxy builds the SOAP XML message, sends it over HTTP and reads the answer.
 * You will find them in soap-client/target/generated-sources after a build.
 *
 * Run it (with the service started):  mvnw -pl soap-client exec:java
 */
public class BillingClient {

    /** Address of the service. Can be changed with -Dbilling.url=... or the BILLING_URL variable. */
    public static String url() {
        String fromProperty = System.getProperty("billing.url");
        if (fromProperty != null) return fromProperty;
        String fromEnvironment = System.getenv("BILLING_URL");
        if (fromEnvironment != null) return fromEnvironment;
        return "http://localhost:8081/billing";
    }

    /** Creates the proxy. Used by this demo, by the GUI and by the REST service. */
    public static BillingService connect() {
        // The proxy reads the WSDL copy inside this jar (no network call needed to create it)
        BillingService_Service service = new BillingService_Service(BillingClient.class.getResource("/wsdl/billing.wsdl"));
        BillingService proxy = service.getBillingPort();
        // ...and sends the messages to the real address of the service
        ((BindingProvider) proxy).getRequestContext().put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, url());
        return proxy;
    }

    public static void main(String[] args) throws Exception {
        BillingService billing = connect();

        // 1. createInvoice: we fill the generated InvoiceRequest class (it has getters/setters)
        InvoiceRequest request = new InvoiceRequest();
        request.setReservationId(System.currentTimeMillis() % 100000);   // a new id each run, so the demo can run again
        request.setMemberName("Youssef Trabelsi");
        request.setMemberEmail("youssef.trabelsi@example.tn");
        request.setPlan(Plan.STUDENT);
        request.setSpaceName("Meeting Room Olive");
        request.setHourlyRate(new BigDecimal("25.000"));
        request.setStart("2026-12-10T09:00");
        request.setEnd("2026-12-10T11:30");

        Invoice invoice = billing.createInvoice(request);
        System.out.println("createInvoice -> " + describe(invoice));

        // 2. getInvoice
        System.out.println("getInvoice    -> " + describe(billing.getInvoice(invoice.getNumber())));

        // 3. listInvoicesByMember
        int count = billing.listInvoicesByMember("youssef.trabelsi@example.tn").size();
        System.out.println("listInvoicesByMember -> " + count + " invoice(s)");

        // 4. An error on purpose: the server answers with a SOAP Fault,
        //    and the proxy turns it into a BillingFault exception
        try {
            billing.getInvoice("INV-0000-0000");
        } catch (BillingFault fault) {
            System.out.println("SOAP Fault received: code=" + fault.getFaultInfo().getCode()
                    + ", message=" + fault.getFaultInfo().getMessage());
        }
    }

    /** One line of text for an invoice. */
    public static String describe(Invoice i) {
        return i.getNumber() + " | " + i.getMemberName() + " | " + i.getSpaceName() + " | " + i.getHours() + " h | subtotal "
                + i.getSubtotal() + " - discount " + i.getDiscount() + " + VAT " + i.getVat() + " = " + i.getTotal() + " TND";
    }
}
