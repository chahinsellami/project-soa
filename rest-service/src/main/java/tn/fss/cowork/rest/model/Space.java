package tn.fss.cowork.rest.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/**
 * MODEL - A space you can book (desk, meeting room...). One object = one row of the "space" table.
 * Same kinds of annotations as Reservation (see the comments there): JPA for the database,
 * Bean Validation for the JSON input.
 */
@Entity
@Table(name = "space")
public class Space {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank
    @Size(min = 2, max = 60)
    @Column(nullable = false, unique = true, length = 60)
    public String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public SpaceKind kind;

    @NotNull
    @Min(1)
    @Max(100)
    @Column(nullable = false)
    public Integer capacity;   // how many people it holds

    @NotNull
    @DecimalMin(value = "0", inclusive = false)   // must be > 0
    @DecimalMax("1000")
    @Digits(integer = 4, fraction = 3)              // at most 3 decimals (millimes)
    @Column(name = "hourly_rate", nullable = false, precision = 7, scale = 3)
    public BigDecimal hourlyRate;   // price in TND per hour
}
