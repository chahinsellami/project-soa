package tn.fss.cowork.rest.business;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Opens the JPA persistence unit. Connection settings come from persistence.xml and can be
 * overridden with -Ddb.url=... or the DB_URL / DB_USER / DB_PASSWORD environment variables.
 */
public final class Database {
    private static EntityManagerFactory emf;

    private Database() {
    }

    public static synchronized EntityManagerFactory emf() {
        if (emf == null) {
            Map<String, String> overrides = new HashMap<>();
            put(overrides, "jakarta.persistence.jdbc.url", "db.url", "DB_URL");
            put(overrides, "jakarta.persistence.jdbc.user", "db.user", "DB_USER");
            put(overrides, "jakarta.persistence.jdbc.password", "db.password", "DB_PASSWORD");
            put(overrides, "hibernate.hbm2ddl.auto", "db.schema", "DB_SCHEMA");
            emf = Persistence.createEntityManagerFactory("cowork", overrides);
        }
        return emf;
    }

    /** Runs the work in one transaction; rolls back if it throws. */
    public static <T> T tx(Function<EntityManager, T> work) {
        EntityManager em = emf().createEntityManager();
        try {
            em.getTransaction().begin();
            T result = work.apply(em);
            em.getTransaction().commit();
            return result;
        } catch (RuntimeException e) {
            if (em.getTransaction().isActive()) em.getTransaction().rollback();
            throw e;
        } finally {
            em.close();
        }
    }

    private static void put(Map<String, String> map, String key, String property, String env) {
        String value = System.getProperty(property, System.getenv(env));
        if (value != null) map.put(key, value);
    }
}
