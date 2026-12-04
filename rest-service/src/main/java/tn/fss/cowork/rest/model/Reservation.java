package tn.fss.cowork.rest.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

/**
 * MODEL - A booking of one space. One object = one row of the "reservation" table.
 * The same class is used for the JSON the client sends and for the JSON we answer.
 *
 * Two kinds of annotations:
 *   JPA (jakarta.persistence)       : how the object is saved in MySQL
 *       @Entity, @Table              -> this class is the table "reservation"
 *       @Id, @GeneratedValue         -> primary key, given by MySQL (AUTO_INCREMENT)
 *       @Column                      -> column name, NOT NULL, length
 *       @Enumerated(STRING)          -> the enum is saved as text ("STUDENT"), not as a number
 *   Bean Validation (jakarta.validation) : checks the JSON sent by the client
 *       @NotBlank, @Email, @NotNull, @Min, @Max -> if one fails, the client gets 400 Bad Request
 *
 * The fields are public so Jackson (JSON) and JPA can read them without getters/setters.
 */
@Entity
@Table(name = "reservation")
public class Reservation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    // Who books
    @NotBlank
    @Column(name = "member_name", nullable = false, length = 60)
    public String memberName;

    @NotBlank
    @Email
    @Column(name = "member_email", nullable = false, length = 100)
    public String memberEmail;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Plan plan;   // decides the discount on the invoice

    // What and when
    @NotNull
    @Column(name = "space_id", nullable = false)
    public Long spaceId;   // id of the booked space (a FOREIGN KEY in cowork.sql)

    @NotNull
    @Column(name = "start_time", nullable = false)
    public LocalDateTime start;

    @NotNull
    @Column(name = "end_time", nullable = false)
    public LocalDateTime end;

    @Min(1)
    @Max(100)
    @Column(nullable = false)
    public int attendees = 1;   // number of people

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Status status;   // a new reservation is always CONFIRMED

    /** Filled once the SOAP billing service has created the invoice (null before). */
    @Column(name = "invoice_number", length = 20)
    public String invoiceNumber;
}
