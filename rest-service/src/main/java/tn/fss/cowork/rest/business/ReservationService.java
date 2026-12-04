package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import tn.fss.cowork.rest.model.Member;
import tn.fss.cowork.rest.model.Reservation;
import tn.fss.cowork.rest.model.ReservationInput;
import tn.fss.cowork.rest.model.Space;
import tn.fss.cowork.rest.model.Status;
import tn.fss.cowork.soapclient.generated.Invoice;

import java.util.List;

public class ReservationService {

    private final BillingGateway billing = new BillingGateway();

    public List<Reservation> list(Long memberId, Long spaceId) {
        return Database.tx(em -> em.createQuery(
                        "select r from Reservation r where (:m is null or r.member.id = :m)"
                                + " and (:s is null or r.space.id = :s) order by r.start", Reservation.class)
                .setParameter("m", memberId).setParameter("s", spaceId).getResultList());
    }

    public Reservation get(long id) {
        return Database.tx(em -> find(em, id));
    }

    public Reservation create(ReservationInput in) {
        return Database.tx(em -> {
            Reservation r = new Reservation();
            in.status = Status.CONFIRMED;
            apply(em, r, in, -1L);
            em.persist(r);
            return r;
        });
    }

    public Reservation update(long id, ReservationInput in) {
        return Database.tx(em -> {
            Reservation r = find(em, id);
            if (in.status == null) in.status = r.status;
            apply(em, r, in, id);
            return r;
        });
    }

    public void delete(long id) {
        Database.tx(em -> {
            em.remove(find(em, id));
            return null;
        });
    }

    /** Asks the SOAP billing service for an invoice and remembers its number on the reservation. */
    public Invoice invoice(long id) {
        Reservation r = get(id);
        if (r.status == Status.CANCELLED) throw ApiException.conflict("A cancelled reservation cannot be invoiced");
        if (r.invoiceNumber != null) throw ApiException.conflict("Reservation " + id + " already has invoice " + r.invoiceNumber);
        Invoice invoice = billing.createInvoice(r);
        Database.tx(em -> {
            find(em, id).invoiceNumber = invoice.getNumber();
            return null;
        });
        return invoice;
    }

    /** Checks every business rule, then copies the input into the entity. */
    private static void apply(EntityManager em, Reservation r, ReservationInput in, long selfId) {
        Member member = em.find(Member.class, in.memberId);
        if (member == null) throw ApiException.badRequest("memberId " + in.memberId + " does not exist");
        Space space = em.find(Space.class, in.spaceId);
        if (space == null) throw ApiException.badRequest("spaceId " + in.spaceId + " does not exist");
        if (!in.end.isAfter(in.start)) throw ApiException.badRequest("end must be after start");
        if (in.attendees > space.capacity)
            throw ApiException.badRequest(space.name + " holds " + space.capacity + " people, not " + in.attendees);
        if (in.status == Status.CONFIRMED) {
            long overlaps = em.createQuery("select count(r) from Reservation r where r.space.id = :s"
                            + " and r.status = :confirmed and r.start < :end and r.end > :start and r.id <> :self", Long.class)
                    .setParameter("s", space.id).setParameter("confirmed", Status.CONFIRMED)
                    .setParameter("start", in.start).setParameter("end", in.end).setParameter("self", selfId)
                    .getSingleResult();
            if (overlaps > 0) throw ApiException.conflict(space.name + " is already booked during that time");
        }
        r.member = member;
        r.space = space;
        r.start = in.start;
        r.end = in.end;
        r.attendees = in.attendees;
        r.status = in.status;
    }

    private static Reservation find(EntityManager em, long id) {
        Reservation r = em.find(Reservation.class, id);
        if (r == null) throw ApiException.notFound("Reservation " + id + " not found");
        return r;
    }
}
