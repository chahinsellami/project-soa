package tn.fss.cowork.rest.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

/**
 * MODEL - A booking of one space by one member. One object = one row of the "reservation" table.
 *
 * @ManyToOne : many reservations can point to the same member (and the same space).
 *              In MySQL this is the foreign key member_id / space_id.
 *              In JSON the whole member and space objects are included, so the GUI can show their names.
 */
@Entity
@Table(name = "reservation")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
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
    public int attendees;   // number of people

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Status status;

    /** Filled once the SOAP billing service has created the invoice (null before). */
    @Column(name = "invoice_number", length = 20)
    public String invoiceNumber;
}
