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

/**
 * SERVICE LAYER - The SOAP web service. It only exposes the business layer on the network.
 *
 * Annotations (JAX-WS reads them to generate the WSDL):
 *   @WebService : this class is a web service (name of the service, of the port, XML namespace)
 *   @WebMethod  : this method is an operation of the service
 *   @WebParam   : name of the parameter in the XML message
 *   @WebResult  : name of the result in the XML message
 */
@WebService(serviceName = "BillingService", portName = "BillingPort",
        targetNamespace = "http://soap.cowork.fss.tn/")
public class BillingService {

    private final BillingManager manager = new BillingManager();

    @WebMethod(operationName = "createInvoice")
    @WebResult(name = "invoice")
    public Invoice createInvoice(@WebParam(name = "request") InvoiceRequest request) throws BillingFault {
        try {
            return manager.createInvoice(request);
        } catch (BillingException e) {
            throw toSoapFault(e);
        }
    }

    @WebMethod(operationName = "getInvoice")
    @WebResult(name = "invoice")
    public Invoice getInvoice(@WebParam(name = "invoiceNumber") String invoiceNumber) throws BillingFault {
        try {
            return manager.getInvoice(invoiceNumber);
        } catch (BillingException e) {
            throw toSoapFault(e);
        }
    }

    @WebMethod(operationName = "listInvoicesByMember")
    @WebResult(name = "invoice")
    public List<Invoice> listInvoicesByMember(@WebParam(name = "memberEmail") String memberEmail) {
        return manager.invoicesOf(memberEmail);
    }

    /** Turns a business error into the SOAP Fault that the client will receive. */
    private static BillingFault toSoapFault(BillingException e) {
        BillingFaultInfo info = new BillingFaultInfo();
        info.code = e.code;
        info.message = e.getMessage();
        return new BillingFault(e.getMessage(), info);
    }
}
