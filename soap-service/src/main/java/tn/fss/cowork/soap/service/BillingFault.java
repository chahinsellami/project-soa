package tn.fss.cowork.soap.service;

import jakarta.xml.ws.WebFault;

/**
 * The error of the billing service. It has a code (NOT_FOUND, INVALID_PERIOD...) and a message.
 *
 * @WebFault tells JAX-WS: when a method throws this exception, send a SOAP Fault to the client.
 * It is declared in the WSDL, so the generated client gets its own BillingFault class too.
 */
@WebFault(name = "BillingFault")
public class BillingFault extends Exception {
    private final BillingFaultInfo faultInfo;

    /** Used by our code: new BillingFault("NOT_FOUND", "No invoice with number ...") */
    public BillingFault(String code, String message) {
        this(message, new BillingFaultInfo());
        faultInfo.code = code;
        faultInfo.message = message;
    }

    /** Required by JAX-WS. */
    public BillingFault(String message, BillingFaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    /** JAX-WS calls this to write the <detail> part of the fault. */
    public BillingFaultInfo getFaultInfo() {
        return faultInfo;
    }
}
