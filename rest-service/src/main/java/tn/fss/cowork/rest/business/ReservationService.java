package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import tn.fss.cowork.rest.model.Member;
import tn.fss.cowork.rest.model.Reservation;
import tn.fss.cowork.rest.model.ReservationInput;
import tn.fss.cowork.rest.model.Space;
import tn.fss.cowork.rest.model.Status;
import tn.fss.cowork.soapclient.generated.Invoice;

import java.util.List;

/**
 * BUSINESS - Everything we can do with reservations, and the booking rules:
 *   - the member and the space must exist                            -> 400
 *   - the end must be after the start                                -> 400
 *   - not more people than the space holds                           -> 400
 *   - no two CONFIRMED reservations of the same space at the same time -> 409
 *   - an invoice only once, and never for a cancelled reservation     -> 409
 */
public class ReservationService {

    private final BillingGateway billing = new BillingGateway();

    /** READ all, with two optional filters (by member, by space). */
    public List<Reservation> list(Long memberId, Long spaceId) {
        return Database.inTransaction(em -> em.createQuery(
                        "select r from Reservation r where (:m is null or r.member.id = :m)"
                                + " and (:s is null or r.space.id = :s) order by r.start", Reservation.class)
                .setParameter("m", memberId)
                .setParameter("s", spaceId)
                .getResultList());
    }

    /** READ one. */
    public Reservation get(long id) {
        return Database.inTransaction(em -> findReservation(em, id));
    }

    /** CREATE: a new reservation is always CONFIRMED. */
    public Reservation create(ReservationInput input) {
        return Database.inTransaction(em -> {
            input.status = Status.CONFIRMED;
            Reservation reservation = new Reservation();
            checkRulesAndCopy(em, reservation, input, -1);
            em.persist(reservation);
            return reservation;
        });
    }

    /** UPDATE: change the times, the space, the people, or the status (cancel / complete). */
    public Reservation update(long id, ReservationInput input) {
        return Database.inTransaction(em -> {
            Reservation reservation = findReservation(em, id);
            if (input.status == null) {
                input.status = reservation.status;   // status not sent = keep the current one
            }
            checkRulesAndCopy(em, reservation, input, id);
            return reservation;
        });
    }

    /** DELETE. */
    public void delete(long id) {
        Database.inTransaction(em -> {
            em.remove(findReservation(em, id));
            return null;
        });
    }

    /**
     * Creates the invoice of a reservation by calling the SOAP billing service,
     * then saves the invoice number on the reservation.
     */
    public Invoice createInvoice(long id) {
        Reservation reservation = get(id);
        if (reservation.status == Status.CANCELLED) {
            throw ApiException.conflict("A cancelled reservation cannot be invoiced");
        }
        if (reservation.invoiceNumber != null) {
            throw ApiException.conflict("Reservation " + id + " already has invoice " + reservation.invoiceNumber);
        }

        Invoice invoice = billing.createInvoice(reservation);   // SOAP call

        Database.inTransaction(em -> {
            findReservation(em, id).invoiceNumber = invoice.getNumber();
            return null;
        });
        return invoice;
    }

    /**
     * Checks every booking rule. If all pass, copies the input into the reservation.
     * selfId = the id of the reservation being changed (-1 for a new one),
     * so it does not "overlap with itself".
     */
    private static void checkRulesAndCopy(EntityManager em, Reservation reservation, ReservationInput input, long selfId) {
        Member member = em.find(Member.class, input.memberId);
        if (member == null) {
            throw ApiException.badRequest("memberId " + input.memberId + " does not exist");
        }
        Space space = em.find(Space.class, input.spaceId);
        if (space == null) {
            throw ApiException.badRequest("spaceId " + input.spaceId + " does not exist");
        }
        if (!input.end.isAfter(input.start)) {
            throw ApiException.badRequest("end must be after start");
        }
        if (input.attendees > space.capacity) {
            throw ApiException.badRequest(space.name + " holds " + space.capacity + " people, not " + input.attendees);
        }

        if (input.status == Status.CONFIRMED) {
            // Two time slots overlap when one starts before the other ends AND ends after the other starts
            long overlaps = em.createQuery(
                            "select count(r) from Reservation r"
                                    + " where r.space.id = :spaceId and r.status = :confirmed"
                                    + " and r.start < :end and r.end > :start"
                                    + " and r.id <> :selfId", Long.class)
                    .setParameter("spaceId", space.id)
                    .setParameter("confirmed", Status.CONFIRMED)
                    .setParameter("start", input.start)
                    .setParameter("end", input.end)
                    .setParameter("selfId", selfId)
                    .getSingleResult();
            if (overlaps > 0) {
                throw ApiException.conflict(space.name + " is already booked during that time");
            }
        }

        reservation.member = member;
        reservation.space = space;
        reservation.start = input.start;
        reservation.end = input.end;
        reservation.attendees = input.attendees;
        reservation.status = input.status;
    }

    /** Finds a reservation or throws 404. */
    private static Reservation findReservation(EntityManager em, long id) {
        Reservation reservation = em.find(Reservation.class, id);
        if (reservation == null) {
            throw ApiException.notFound("Reservation " + id + " not found");
        }
        return reservation;
    }
}
