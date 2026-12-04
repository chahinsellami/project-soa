package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import tn.fss.cowork.rest.model.Space;
import tn.fss.cowork.rest.model.SpaceKind;

import java.util.List;

public class SpaceService {

    public List<Space> list(SpaceKind kind, Integer minCapacity) {
        return Database.tx(em -> em.createQuery(
                        "select s from Space s where (:kind is null or s.kind = :kind)"
                                + " and s.capacity >= :min order by s.id", Space.class)
                .setParameter("kind", kind)
                .setParameter("min", minCapacity == null ? 0 : minCapacity)
                .getResultList());
    }

    public Space get(long id) {
        return Database.tx(em -> find(em, id));
    }

    public Space create(Space s) {
        s.id = null;
        return Database.tx(em -> {
            checkNameFree(em, s.name, -1L);
            em.persist(s);
            return s;
        });
    }

    public Space update(long id, Space changes) {
        return Database.tx(em -> {
            Space s = find(em, id);
            checkNameFree(em, changes.name, id);
            s.name = changes.name;
            s.kind = changes.kind;
            s.capacity = changes.capacity;
            s.hourlyRate = changes.hourlyRate;
            return s;
        });
    }

    public void delete(long id) {
        Database.tx(em -> {
            Space s = find(em, id);
            long bookings = em.createQuery("select count(r) from Reservation r where r.space.id = :id", Long.class)
                    .setParameter("id", id).getSingleResult();
            if (bookings > 0)
                throw ApiException.conflict("Space " + id + " has " + bookings + " reservation(s); delete them first");
            em.remove(s);
            return null;
        });
    }

    static Space find(EntityManager em, long id) {
        Space s = em.find(Space.class, id);
        if (s == null) throw ApiException.notFound("Space " + id + " not found");
        return s;
    }

    private static void checkNameFree(EntityManager em, String name, long exceptId) {
        long n = em.createQuery("select count(s) from Space s where lower(s.name) = lower(:n) and s.id <> :id", Long.class)
                .setParameter("n", name).setParameter("id", exceptId).getSingleResult();
        if (n > 0) throw ApiException.conflict("A space named " + name + " already exists");
    }
}
