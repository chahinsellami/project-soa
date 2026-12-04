package tn.fss.cowork.rest.business;

import tn.fss.cowork.rest.model.Member;
import tn.fss.cowork.rest.model.Plan;

import java.util.List;

public class MemberService {

    public List<Member> list(Plan plan) {
        return Database.tx(em -> em.createQuery(
                        "select m from Member m where :plan is null or m.plan = :plan order by m.id", Member.class)
                .setParameter("plan", plan).getResultList());
    }

    public Member get(long id) {
        return Database.tx(em -> {
            Member m = em.find(Member.class, id);
            if (m == null) throw ApiException.notFound("Member " + id + " not found");
            return m;
        });
    }

    public Member create(Member m) {
        m.id = null;
        return Database.tx(em -> {
            checkEmailFree(em, m.email, -1L);
            em.persist(m);
            return m;
        });
    }

    public Member update(long id, Member changes) {
        return Database.tx(em -> {
            Member m = em.find(Member.class, id);
            if (m == null) throw ApiException.notFound("Member " + id + " not found");
            checkEmailFree(em, changes.email, id);
            m.fullName = changes.fullName;
            m.email = changes.email;
            m.phone = changes.phone;
            m.plan = changes.plan;
            return m;
        });
    }

    public void delete(long id) {
        Database.tx(em -> {
            Member m = em.find(Member.class, id);
            if (m == null) throw ApiException.notFound("Member " + id + " not found");
            long bookings = em.createQuery("select count(r) from Reservation r where r.member.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            if (bookings > 0)
                throw ApiException.conflict("Member " + id + " has " + bookings + " reservation(s); delete them first");
            em.remove(m);
            return null;
        });
    }

    private static void checkEmailFree(jakarta.persistence.EntityManager em, String email, long exceptId) {
        long n = em.createQuery("select count(m) from Member m where lower(m.email) = lower(:e) and m.id <> :id", Long.class)
                .setParameter("e", email).setParameter("id", exceptId).getSingleResult();
        if (n > 0) throw ApiException.conflict("Email " + email + " is already used by another member");
    }
}
