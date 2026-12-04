package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import tn.fss.cowork.rest.model.Space;

import java.util.List;

/**
 * BUSINESS - Everything we can do with spaces (the CRUD).
 * Two rules are checked by MySQL itself (see cowork.sql), which then answers 409 through ErrorMapper:
 *   - two spaces cannot have the same name            (UNIQUE)
 *   - a space that has reservations cannot be deleted (FOREIGN KEY ... RESTRICT)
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

    /** DELETE. */
    public void delete(long id) {
        Database.inTransaction(em -> {
            em.remove(findSpace(em, id));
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
