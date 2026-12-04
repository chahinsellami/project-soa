package tn.fss.cowork.rest.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name = "member")
public class Member {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @NotBlank @Size(min = 2, max = 60)
    @Column(name = "full_name", nullable = false, length = 60)
    public String fullName;

    @NotBlank @Email @Size(max = 100)
    @Column(nullable = false, unique = true, length = 100)
    public String email;

    @Pattern(regexp = "[2-9][0-9]{7}", message = "must be 8 digits (Tunisian number)")
    @Column(length = 8)
    public String phone;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    public Plan plan;
}
