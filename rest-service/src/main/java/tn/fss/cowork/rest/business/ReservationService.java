package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import tn.fss.cowork.rest.model.Reservation;
import tn.fss.cowork.rest.model.Space;
import tn.fss.cowork.rest.model.Status;
import tn.fss.cowork.soapclient.generated.Invoice;

import java.util.List;

/**
 * BUSINESS - Everything we can do with reservations, and the booking rules:
 *   - the space must exist                                             -> 400
 *   - the end must be after the start                                  -> 400
 *   - not more people than the space holds                             -> 400
 *   - no two CONFIRMED reservations of the same space at the same time -> 409
 *   - an invoice only once, and never for a cancelled reservation      -> 409
 */
public class ReservationService {

    private final BillingGateway billing = new BillingGateway();

    /** READ all. */
    public List<Reservation> list() {
        return Database.inTransaction(em ->
                em.createQuery("select r from Reservation r order by r.start", Reservation.class).getResultList());
    }

    /** READ one. */
    public Reservation get(long id) {
        return Database.inTransaction(em -> findReservation(em, id));
    }

    /** CREATE: a new reservation is always CONFIRMED. */
    public Reservation create(Reservation reservation) {
        reservation.id = null;              // MySQL gives the id
        reservation.status = Status.CONFIRMED;
        reservation.invoiceNumber = null;   // only the invoice step can set it
        return Database.inTransaction(em -> {
            checkRules(em, reservation, -1);
            em.persist(reservation);
            return reservation;
        });
    }

    /** UPDATE: change the booking, or its status (cancel / complete). */
    public Reservation update(long id, Reservation newValues) {
        return Database.inTransaction(em -> {
            Reservation reservation = findReservation(em, id);
            if (newValues.status == null) {
                newValues.status = reservation.status;   // status not sent = keep the current one
            }
            checkRules(em, newValues, id);
            reservation.memberName = newValues.memberName;
            reservation.memberEmail = newValues.memberEmail;
            reservation.plan = newValues.plan;
            reservation.spaceId = newValues.spaceId;
            reservation.start = newValues.start;
            reservation.end = newValues.end;
            reservation.attendees = newValues.attendees;
            reservation.status = newValues.status;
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
        Space space = Database.inTransaction(em -> SpaceService.findSpace(em, reservation.spaceId));
        Invoice invoice = billing.createInvoice(reservation, space);   // SOAP call
        Database.inTransaction(em -> {
            findReservation(em, id).invoiceNumber = invoice.getNumber();
            return null;
        });
        return invoice;
    }

    /**
     * Checks every booking rule; throws an error if one fails.
     * selfId = the id of the reservation being changed (-1 for a new one),
     * so it does not "overlap with itself".
     */
    private static void checkRules(EntityManager em, Reservation r, long selfId) {
        Space space = em.find(Space.class, r.spaceId);
        if (space == null) {
            throw ApiException.badRequest("spaceId " + r.spaceId + " does not exist");
        }
        if (!r.end.isAfter(r.start)) {
            throw ApiException.badRequest("end must be after start");
        }
        if (r.attendees > space.capacity) {
            throw ApiException.badRequest(space.name + " holds " + space.capacity + " people, not " + r.attendees);
        }
        if (r.status == Status.CONFIRMED) {
            // Two time slots overlap when one starts before the other ends AND ends after the other starts
            long overlaps = em.createQuery(
                            "select count(r) from Reservation r"
                                    + " where r.spaceId = :spaceId and r.status = :confirmed"
                                    + " and r.start < :end and r.end > :start"
                                    + " and r.id <> :selfId", Long.class)
                    .setParameter("spaceId", r.spaceId)
                    .setParameter("confirmed", Status.CONFIRMED)
                    .setParameter("start", r.start)
                    .setParameter("end", r.end)
                    .setParameter("selfId", selfId)
                    .getSingleResult();
            if (overlaps > 0) {
                throw ApiException.conflict(space.name + " is already booked during that time");
            }
        }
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
