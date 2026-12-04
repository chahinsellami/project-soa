package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import tn.fss.cowork.rest.model.Space;

import java.util.List;

/**
 * BUSINESS - Everything we can do with spaces (the CRUD) and its rules:
 *   - a space that does not exist                     -> 404
 *   - a space that has reservations cannot be deleted -> 409
 *   - two spaces cannot have the same name            -> 409, checked by the database itself
 *     (UNIQUE column), ErrorMapper turns its refusal into 409
 */
public class SpaceService {

    /** READ all. */
    public List<Space> list() {
        return Database.inTransaction(em ->
                em.createQuery("select s from Space s order by s.id", Space.class).getResultList());
    }

    /** READ one. */
    public Space get(long id) {
        return Database.inTransaction(em -> findSpace(em, id));
    }

    /** CREATE. */
    public Space create(Space space) {
        space.id = null;   // MySQL gives the id
        return Database.inTransaction(em -> {
            em.persist(space);
            return space;
        });
    }

    /** UPDATE: change the fields of the found space; JPA saves them at commit. */
    public Space update(long id, Space newValues) {
        return Database.inTransaction(em -> {
            Space space = findSpace(em, id);
            space.name = newValues.name;
            space.kind = newValues.kind;
            space.capacity = newValues.capacity;
            space.hourlyRate = newValues.hourlyRate;
            return space;
        });
    }

    /** DELETE, refused (409) while reservations still point to this space. */
    public void delete(long id) {
        Database.inTransaction(em -> {
            Space space = findSpace(em, id);
            long reservations = em.createQuery("select count(r) from Reservation r where r.spaceId = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (reservations > 0) {
                throw ApiException.conflict(space.name + " has " + reservations + " reservation(s); delete them first");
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
}
