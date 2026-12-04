package tn.fss.cowork.rest.business;

import jakarta.xml.ws.WebServiceException;
import tn.fss.cowork.rest.model.Reservation;
import tn.fss.cowork.rest.model.Space;
import tn.fss.cowork.soapclient.BillingClient;
import tn.fss.cowork.soapclient.generated.BillingFault;
import tn.fss.cowork.soapclient.generated.Invoice;
import tn.fss.cowork.soapclient.generated.InvoiceRequest;
import tn.fss.cowork.soapclient.generated.Plan;

/**
 * BUSINESS - The REST service calling the SOAP service ("service composition").
 * It uses the same generated proxy as the console client (module soap-client).
 */
public class BillingGateway {

    public Invoice createInvoice(Reservation reservation, Space space) {
        // 1. Copy the reservation into the SOAP request object
        InvoiceRequest request = new InvoiceRequest();
        request.setReservationId(reservation.id);
        request.setMemberName(reservation.memberName);
        request.setMemberEmail(reservation.memberEmail);
        request.setPlan(Plan.valueOf(reservation.plan.name()));   // our enum -> the generated enum
        request.setSpaceName(space.name);
        request.setHourlyRate(space.hourlyRate);
        request.setStart(reservation.start.toString());
        request.setEnd(reservation.end.toString());

        // Technical detail: Tomcat's threads cannot find the JAX-WS library by themselves when the
        // server is started with "mvnw exec:java", so we lend them our class loader during the call.
        Thread thread = Thread.currentThread();
        ClassLoader previous = thread.getContextClassLoader();
        thread.setContextClassLoader(BillingGateway.class.getClassLoader());

        // 2. Call the SOAP service and turn its errors into HTTP errors
        try {
            return BillingClient.connect().createInvoice(request);
        } catch (BillingFault fault) {
            // the SOAP service refused (SOAP Fault) -> 409 Conflict
            throw ApiException.conflict("Billing refused: " + fault.getFaultInfo().getMessage());
        } catch (WebServiceException down) {
            // the SOAP service is not running -> 503 Service Unavailable
            throw new ApiException(503, "Billing SOAP service is unreachable at " + BillingClient.url());
        } finally {
            thread.setContextClassLoader(previous);
        }
    }
}
