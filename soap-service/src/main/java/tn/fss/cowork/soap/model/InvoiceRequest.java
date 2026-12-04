package tn.fss.cowork.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlType;
import jakarta.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** What the caller sends to get an invoice for one reservation. */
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
    @XmlElement(required = true) @XmlJavaTypeAdapter(LocalDateTimeAdapter.class) public LocalDateTime start;
    @XmlElement(required = true) @XmlJavaTypeAdapter(LocalDateTimeAdapter.class) public LocalDateTime end;
}
