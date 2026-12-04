package tn.fss.cowork.soap.service;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlType;

/** Detail element carried inside the SOAP Fault. */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "billingFaultInfo", propOrder = {"code", "message"})
public class BillingFaultInfo {
    public String code;
    public String message;
}
