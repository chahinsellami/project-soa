package tn.fss.cowork.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * MODEL - The business object returned by the SOAP service. Amounts are in TND.
 * JAXB converts it to XML (<invoice><number>INV-2026-0001</number>...</invoice>).
 * @XmlRootElement lets JAXB write it as a whole XML document on its own (see JaxbDemo).
 */
@XmlRootElement(name = "invoice")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "invoice", propOrder = {"number", "reservationId", "memberName", "memberEmail", "spaceName",
        "hours", "subtotal", "discount", "vat", "total", "issuedAt"})
public class Invoice {
    public String number;          // e.g. INV-2026-0001
    public long reservationId;
    public String memberName;
    public String memberEmail;
    public String spaceName;
    public BigDecimal hours;       // e.g. 2.50
    public BigDecimal subtotal;    // hourly rate x hours
    public BigDecimal discount;    // depends on the plan
    public BigDecimal vat;         // 19% of (subtotal - discount)
    public BigDecimal total;       // subtotal - discount + vat
    @XmlJavaTypeAdapter(LocalDateTimeAdapter.class) public LocalDateTime issuedAt;
}
