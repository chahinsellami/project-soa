package tn.fss.cowork.rest.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

@Entity
@Table(name = "space")
public class Space {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank @Size(min = 2, max = 60)
    @Column(nullable = false, unique = true, length = 60)
    public String name;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public SpaceKind kind;

    @NotNull @Min(1) @Max(100)
    @Column(nullable = false)
    public Integer capacity;

    @NotNull @DecimalMin(value = "0", inclusive = false) @DecimalMax("1000") @Digits(integer = 4, fraction = 3)
    @Column(name = "hourly_rate", nullable = false, precision = 7, scale = 3)
    public BigDecimal hourlyRate;
}
