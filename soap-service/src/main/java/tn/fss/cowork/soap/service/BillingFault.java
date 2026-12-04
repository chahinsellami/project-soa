package tn.fss.cowork.soap.service;

import jakarta.xml.ws.WebFault;

/**
 * SERVICE LAYER - The SOAP error of this service.
 * @WebFault tells JAX-WS: when a method throws this exception, send a SOAP Fault to the client.
 * It is declared in the WSDL, so the generated client gets its own BillingFault class too.
 */
@WebFault(name = "BillingFault")
public class BillingFault extends Exception {
    private final BillingFaultInfo faultInfo;

    public BillingFault(String message, BillingFaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    /** JAX-WS calls this to write the <detail> part of the fault. */
    public BillingFaultInfo getFaultInfo() {
        return faultInfo;
    }
}
