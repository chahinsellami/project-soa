package tn.fss.cowork.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.fss.cowork.soap.business.BillingException;
import tn.fss.cowork.soap.business.BillingManager;
import tn.fss.cowork.soap.model.Invoice;
import tn.fss.cowork.soap.model.InvoiceRequest;

import java.util.List;
import java.util.function.Supplier;

/** Service layer: exposes the billing business logic as a SOAP web service. */
@WebService(serviceName = "BillingService", portName = "BillingPort",
        targetNamespace = "http://soap.cowork.fss.tn/")
public class BillingService {

    private final BillingManager manager = new BillingManager();

    @WebMethod(operationName = "createInvoice")
    @WebResult(name = "invoice")
    public Invoice createInvoice(@WebParam(name = "request") InvoiceRequest request) throws BillingFault {
        return call(() -> manager.createInvoice(request));
    }

    @WebMethod(operationName = "getInvoice")
    @WebResult(name = "invoice")
    public Invoice getInvoice(@WebParam(name = "invoiceNumber") String invoiceNumber) throws BillingFault {
        return call(() -> manager.getInvoice(invoiceNumber));
    }

    @WebMethod(operationName = "listInvoicesByMember")
    @WebResult(name = "invoice")
    public List<Invoice> listInvoicesByMember(@WebParam(name = "memberEmail") String memberEmail) throws BillingFault {
        return call(() -> manager.invoicesOf(memberEmail));
    }

    /** Turns business errors into SOAP Faults. */
    private static <T> T call(Supplier<T> action) throws BillingFault {
        try {
            return action.get();
        } catch (BillingException e) {
            BillingFaultInfo info = new BillingFaultInfo();
            info.code = e.code;
            info.message = e.getMessage();
            throw new BillingFault(e.getMessage(), info);
        }
    }
}
