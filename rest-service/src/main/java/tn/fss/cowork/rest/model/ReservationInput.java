package tn.fss.cowork.rest.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/** JSON body for POST/PUT /reservations: refers to member and space by id. */
public class ReservationInput {
    @NotNull public Long memberId;
    @NotNull public Long spaceId;
    @NotNull public LocalDateTime start;
    @NotNull public LocalDateTime end;
    @Min(1) @Max(100) public int attendees = 1;
    /** Optional on PUT (to cancel or complete); new reservations are always CONFIRMED. */
    public Status status;
}
