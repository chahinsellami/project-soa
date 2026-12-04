package tn.fss.cowork.rest.business;

import jakarta.xml.ws.WebServiceException;
import tn.fss.cowork.rest.model.Reservation;
import tn.fss.cowork.soapclient.BillingClient;
import tn.fss.cowork.soapclient.generated.BillingFault;
import tn.fss.cowork.soapclient.generated.Invoice;
import tn.fss.cowork.soapclient.generated.InvoiceRequest;
import tn.fss.cowork.soapclient.generated.Plan;

/** Service composition: the REST service calls the SOAP billing service through its generated proxy. */
public class BillingGateway {

    public Invoice createInvoice(Reservation r) {
        InvoiceRequest req = new InvoiceRequest();
        req.setReservationId(r.id);
        req.setMemberName(r.member.fullName);
        req.setMemberEmail(r.member.email);
        req.setPlan(Plan.valueOf(r.member.plan.name()));
        req.setSpaceName(r.space.name);
        req.setHourlyRate(r.space.hourlyRate);
        req.setStart(r.start.toString());
        req.setEnd(r.end.toString());
        Thread thread = Thread.currentThread();
        ClassLoader previous = thread.getContextClassLoader();
        // Tomcat request threads do not see JAX-WS/JAXB when started with mvn exec:java
        thread.setContextClassLoader(BillingGateway.class.getClassLoader());
        try {
            return BillingClient.connect().createInvoice(req);
        } catch (BillingFault fault) {
            throw ApiException.conflict("Billing refused: " + fault.getFaultInfo().getMessage());
        } catch (WebServiceException down) {
            throw new ApiException(503, "Billing SOAP service is unreachable at " + BillingClient.url());
        } finally {
            thread.setContextClassLoader(previous);
        }
    }
}
