package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import tn.fss.cowork.rest.model.Member;
import tn.fss.cowork.rest.model.Plan;

import java.util.List;

/**
 * BUSINESS - Everything we can do with members (the CRUD) and its rules:
 *   - two members cannot have the same email           -> 409
 *   - a member who has reservations cannot be deleted  -> 409
 *   - a member that does not exist                     -> 404
 */
public class MemberService {

    /** READ all. If plan is given, only the members with that plan. */
    public List<Member> list(Plan plan) {
        return Database.inTransaction(em -> em.createQuery(
                        // ":plan is null or ..." means: no filter when no plan is given
                        "select m from Member m where :plan is null or m.plan = :plan order by m.id", Member.class)
                .setParameter("plan", plan)
                .getResultList());
    }

    /** READ one. */
    public Member get(long id) {
        return Database.inTransaction(em -> findMember(em, id));
    }

    /** CREATE. */
    public Member create(Member member) {
        member.id = null;   // the id is always given by the database
        return Database.inTransaction(em -> {
            checkEmailIsFree(em, member.email, -1);
            em.persist(member);   // INSERT
            return member;
        });
    }

    /** UPDATE: copies the new values into the saved member (JPA saves the changes at commit). */
    public Member update(long id, Member newValues) {
        return Database.inTransaction(em -> {
            Member member = findMember(em, id);
            checkEmailIsFree(em, newValues.email, id);
            member.fullName = newValues.fullName;
            member.email = newValues.email;
            member.phone = newValues.phone;
            member.plan = newValues.plan;
            return member;
        });
    }

    /** DELETE. */
    public void delete(long id) {
        Database.inTransaction(em -> {
            Member member = findMember(em, id);
            long reservations = em.createQuery("select count(r) from Reservation r where r.member.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (reservations > 0) {
                throw ApiException.conflict("Member " + id + " has " + reservations + " reservation(s); delete them first");
            }
            em.remove(member);   // DELETE
            return null;
        });
    }

    /** Finds a member or throws 404. */
    static Member findMember(EntityManager em, long id) {
        Member member = em.find(Member.class, id);
        if (member == null) {
            throw ApiException.notFound("Member " + id + " not found");
        }
        return member;
    }

    /** Throws 409 if another member (not exceptId) already uses this email. */
    private static void checkEmailIsFree(EntityManager em, String email, long exceptId) {
        long count = em.createQuery(
                        "select count(m) from Member m where lower(m.email) = lower(:email) and m.id <> :exceptId", Long.class)
                .setParameter("email", email)
                .setParameter("exceptId", exceptId)
                .getSingleResult();
        if (count > 0) {
            throw ApiException.conflict("Email " + email + " is already used by another member");
        }
    }
}
