package tn.fss.cowork.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;

import java.math.BigDecimal;

/**
 * MODEL - What the client sends to createInvoice: the details of one reservation.
 *
 * JAXB annotations (they decide how this object looks in the SOAP XML message):
 *   @XmlAccessorType(FIELD) : JAXB reads the fields directly (no getters needed)
 *   @XmlType(propOrder)     : the order of the elements in the XML (and in the WSDL's XSD)
 *   @XmlElement(required)   : the element is mandatory in the XSD (minOccurs="1")
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "invoiceRequest", propOrder = {"reservationId", "memberName", "memberEmail", "plan",
        "spaceName", "hourlyRate", "start", "end"})
public class InvoiceRequest {
    @XmlElement(required = true) public long reservationId;
    @XmlElement(required = true) public String memberName;
    @XmlElement(required = true) public String memberEmail;
    @XmlElement(required = true) public Plan plan;
    @XmlElement(required = true) public String spaceName;
    @XmlElement(required = true) public BigDecimal hourlyRate;

    // Dates are plain text, e.g. 2026-12-10T09:00 (BillingManager reads them)
    @XmlElement(required = true) public String start;
    @XmlElement(required = true) public String end;
}
