package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import tn.fss.cowork.rest.model.Space;
import tn.fss.cowork.rest.model.SpaceKind;

import java.util.List;

/**
 * BUSINESS - Everything we can do with spaces (the CRUD) and its rules:
 *   - two spaces cannot have the same name            -> 409
 *   - a space that has reservations cannot be deleted -> 409
 *   - a space that does not exist                     -> 404
 */
public class SpaceService {

    /** READ all, with two optional filters: the kind, and a minimum capacity. */
    public List<Space> list(SpaceKind kind, Integer minCapacity) {
        int minimum = (minCapacity == null) ? 0 : minCapacity;
        return Database.inTransaction(em -> em.createQuery(
                        "select s from Space s where (:kind is null or s.kind = :kind) and s.capacity >= :min order by s.id",
                        Space.class)
                .setParameter("kind", kind)
                .setParameter("min", minimum)
                .getResultList());
    }

    /** READ one. */
    public Space get(long id) {
        return Database.inTransaction(em -> findSpace(em, id));
    }

    /** CREATE. */
    public Space create(Space space) {
        space.id = null;
        return Database.inTransaction(em -> {
            checkNameIsFree(em, space.name, -1);
            em.persist(space);
            return space;
        });
    }

    /** UPDATE. */
    public Space update(long id, Space newValues) {
        return Database.inTransaction(em -> {
            Space space = findSpace(em, id);
            checkNameIsFree(em, newValues.name, id);
            space.name = newValues.name;
            space.kind = newValues.kind;
            space.capacity = newValues.capacity;
            space.hourlyRate = newValues.hourlyRate;
            return space;
        });
    }

    /** DELETE. */
    public void delete(long id) {
        Database.inTransaction(em -> {
            Space space = findSpace(em, id);
            long reservations = em.createQuery("select count(r) from Reservation r where r.space.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (reservations > 0) {
                throw ApiException.conflict("Space " + id + " has " + reservations + " reservation(s); delete them first");
            }
            em.remove(space);
            return null;
        });
    }

    /** Finds a space or throws 404. */
    static Space findSpace(EntityManager em, long id) {
        Space space = em.find(Space.class, id);
        if (space == null) {
            throw ApiException.notFound("Space " + id + " not found");
        }
        return space;
    }

    /** Throws 409 if another space (not exceptId) already has this name. */
    private static void checkNameIsFree(EntityManager em, String name, long exceptId) {
        long count = em.createQuery(
                        "select count(s) from Space s where lower(s.name) = lower(:name) and s.id <> :exceptId", Long.class)
                .setParameter("name", name)
                .setParameter("exceptId", exceptId)
                .getSingleResult();
        if (count > 0) {
            throw ApiException.conflict("A space named " + name + " already exists");
        }
    }
}
