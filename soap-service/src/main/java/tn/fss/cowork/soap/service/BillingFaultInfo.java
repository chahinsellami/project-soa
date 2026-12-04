package tn.fss.cowork.soap.service;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/**
 * SERVICE LAYER - The details inside a SOAP Fault, sent to the client in <detail>:
 *   <BillingFault><code>NOT_FOUND</code><message>No invoice with number ...</message></BillingFault>
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "billingFaultInfo", propOrder = {"code", "message"})
public class BillingFaultInfo {
    public String code;
    public String message;
}
