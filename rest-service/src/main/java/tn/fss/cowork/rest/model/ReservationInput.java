package tn.fss.cowork.rest.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

/**
 * MODEL - The JSON the client sends to create or change a reservation.
 * It is not saved as is: the client gives only the ids of the member and the space,
 * for example {"memberId":1, "spaceId":2, "start":"2026-12-20T09:00", "end":"2026-12-20T11:00", "attendees":4}
 */
public class ReservationInput {
    @NotNull public Long memberId;
    @NotNull public Long spaceId;
    @NotNull public LocalDateTime start;
    @NotNull public LocalDateTime end;
    @Min(1) @Max(100) public int attendees = 1;

    /** Only used by PUT (to cancel or complete). A new reservation is always CONFIRMED. */
    public Status status;
}
