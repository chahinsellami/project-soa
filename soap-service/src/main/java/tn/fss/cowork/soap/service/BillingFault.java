package tn.fss.cowork.soap.service;

import jakarta.xml.ws.WebFault;

/** Checked exception declared in the WSDL: JAX-WS sends it to the client as a SOAP Fault. */
@WebFault(name = "BillingFault")
public class BillingFault extends Exception {
    private final BillingFaultInfo faultInfo;

    public BillingFault(String message, BillingFaultInfo faultInfo) {
        super(message);
        this.faultInfo = faultInfo;
    }

    public BillingFaultInfo getFaultInfo() {
        return faultInfo;
    }
}
