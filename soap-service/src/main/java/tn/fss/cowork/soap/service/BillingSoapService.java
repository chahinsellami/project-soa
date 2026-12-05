package tn.fss.cowork.soap.service;

import jakarta.jws.WebMethod;
import jakarta.jws.WebParam;
import jakarta.jws.WebResult;
import jakarta.jws.WebService;
import tn.fss.cowork.soap.business.BillingManager;
import tn.fss.cowork.soap.model.Invoice;
import tn.fss.cowork.soap.model.InvoiceRequest;

/**
 * SERVICE LAYER - The SOAP web service. It only exposes the business layer on the network.
 *
 * Annotations (JAX-WS reads them to generate the WSDL):
 *   @WebService : this class is a web service (name of the service, of the port, XML namespace)
 *   @WebMethod  : this method is an operation of the service
 *   @WebParam   : name of the parameter in the XML message
 *   @WebResult  : name of the result in the XML message
 *   throws BillingFault : the operation can answer with a SOAP Fault
 */
// name = the portType in the WSDL; set so the contract keeps "BillingService" even though the Java class is BillingSoapService
@WebService(name = "BillingService", serviceName = "BillingService", portName = "BillingPort",
        targetNamespace = "http://soap.cowork.fss.tn/")
public class BillingSoapService {

    private final BillingManager manager = new BillingManager();

    @WebMethod(operationName = "createInvoice")
    @WebResult(name = "invoice")
    public Invoice createInvoice(@WebParam(name = "request") InvoiceRequest request) throws BillingFault {
        return manager.createInvoice(request);
    }

    @WebMethod(operationName = "getInvoice")
    @WebResult(name = "invoice")
    public Invoice getInvoice(@WebParam(name = "invoiceNumber") String invoiceNumber) throws BillingFault {
        return manager.getInvoice(invoiceNumber);
    }
}
