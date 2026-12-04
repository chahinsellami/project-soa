package tn.fss.cowork.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Business object returned by the SOAP service; JAXB turns it into XML. Amounts are in TND. */
@XmlRootElement(name = "invoice")
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "invoice", propOrder = {"number", "reservationId", "memberName", "memberEmail", "spaceName",
        "hours", "subtotal", "discount", "vat", "total", "issuedAt"})
public class Invoice {
    public String number;
    public long reservationId;
    public String memberName;
    public String memberEmail;
    public String spaceName;
    public BigDecimal hours;
    public BigDecimal subtotal;
    public BigDecimal discount;
    public BigDecimal vat;
    public BigDecimal total;
    @XmlJavaTypeAdapter(LocalDateTimeAdapter.class) public LocalDateTime issuedAt;
}
