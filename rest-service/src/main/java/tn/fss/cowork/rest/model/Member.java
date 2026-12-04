package tn.fss.cowork.rest.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * MODEL - A member of the coworking space. One object = one row of the "member" table.
 *
 * Two kinds of annotations:
 *   JPA (jakarta.persistence)       : how the object is saved in MySQL
 *       @Entity, @Table              -> this class is the table "member"
 *       @Id, @GeneratedValue         -> primary key, given by MySQL (AUTO_INCREMENT)
 *       @Column                      -> column name, NOT NULL, UNIQUE, length
 *       @Enumerated(STRING)          -> the enum is saved as text ("STUDENT"), not as a number
 *   Bean Validation (jakarta.validation) : checks the JSON sent by the client
 *       @NotBlank, @Size, @Email, @Pattern, @NotNull -> if one fails, the client gets 400 Bad Request
 *
 * The fields are public so Jackson (JSON) and JPA can read them without getters/setters.
 */
@Entity
@Table(name = "member")
public class Member {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank
    @Size(min = 2, max = 60)
    @Column(name = "full_name", nullable = false, length = 60)
    public String fullName;

    @NotBlank
    @Email
    @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    public String email;

    @Pattern(regexp = "[2-9][0-9]{7}", message = "must be 8 digits (Tunisian number)")
    @Column(length = 8)
    public String phone;   // optional

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Plan plan;
}
