package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * BUSINESS - Access to the database with JPA.
 *
 * The settings (MySQL address, user, password) are in src/main/resources/META-INF/persistence.xml.
 * They can be changed without touching the code:
 *   system property  -Ddb.url=...  -Ddb.user=...  -Ddb.password=...
 *   or environment   DB_URL, DB_USER, DB_PASSWORD
 */
public final class Database {

    // Created once, then shared: it holds the connection pool to MySQL
    private static EntityManagerFactory factory;

    private Database() {
    }

    /** Opens the persistence unit "cowork" the first time it is needed. */
    public static synchronized EntityManagerFactory factory() {
        if (factory == null) {
            Map<String, String> settings = new HashMap<>();
            copySetting(settings, "jakarta.persistence.jdbc.url", "db.url", "DB_URL");
            copySetting(settings, "jakarta.persistence.jdbc.user", "db.user", "DB_USER");
            copySetting(settings, "jakarta.persistence.jdbc.password", "db.password", "DB_PASSWORD");
            copySetting(settings, "hibernate.hbm2ddl.auto", "db.schema", "DB_SCHEMA");
            factory = Persistence.createEntityManagerFactory("cowork", settings);
        }
        return factory;
    }

    /**
     * Runs some database work inside ONE transaction:
     *   - if the work succeeds, the changes are saved (commit)
     *   - if it throws an error, every change is cancelled (rollback)
     *
     * It is used like this in the services:
     *     Member m = Database.inTransaction(em -> em.find(Member.class, id));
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

    /** Uses the system property, else the environment variable, else keeps persistence.xml's value. */
    private static void copySetting(Map<String, String> settings, String jpaKey, String property, String envVariable) {
        String value = System.getProperty(property);
        if (value == null) value = System.getenv(envVariable);
        if (value != null) settings.put(jpaKey, value);
    }
}
