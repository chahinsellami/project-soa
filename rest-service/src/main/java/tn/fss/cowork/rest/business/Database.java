package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.function.Function;

/**
 * BUSINESS - Access to the database with JPA.
 *
 * The settings (MySQL address, user, password) are in src/main/resources/META-INF/persistence.xml.
 * They can be changed when starting, without touching the code, e.g.
 *   -Djakarta.persistence.jdbc.url=jdbc:mysql://otherhost:3306/cowork  -Djakarta.persistence.jdbc.password=secret
 */
public final class Database {

    // Created once, then shared: it holds the connection pool to MySQL
    private static EntityManagerFactory factory;

    private Database() {
    }

    /** Opens the persistence unit "cowork" the first time it is needed. */
    public static synchronized EntityManagerFactory factory() {
        if (factory == null) {
            // the -D settings given at start replace the values of persistence.xml
            factory = Persistence.createEntityManagerFactory("cowork", System.getProperties());
        }
        return factory;
    }

    /**
     * Runs some database work inside ONE transaction:
     *   - if the work succeeds, the changes are saved (commit)
     *   - if it throws an error, every change is cancelled (rollback)
     *
     * It is used like this in the services:
     *     Space s = Database.inTransaction(em -> em.find(Space.class, id));
     * "em" is the EntityManager: the JPA object that reads and writes the entities.
     */
    public static <T> T inTransaction(Function<EntityManager, T> work) {
        EntityManager em = factory().createEntityManager();
        try {
            em.getTransaction().begin();
            T result = work.apply(em);
            em.getTransaction().commit();
            return result;
        } catch (RuntimeException error) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw error;
        } finally {
            em.close();
        }
    }
}
