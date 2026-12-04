package tn.fss.cowork.rest.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "reservation")
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    public Member member;

    @ManyToOne(optional = false)
    @JoinColumn(name = "space_id", nullable = false)
    public Space space;

    @Column(name = "start_time", nullable = false)
    public LocalDateTime start;

    @Column(name = "end_time", nullable = false)
    public LocalDateTime end;

    @Column(nullable = false)
    public int attendees;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Status status;

    /** Set once the SOAP billing service has issued an invoice. */
    @Column(name = "invoice_number", length = 20)
    public String invoiceNumber;
}
