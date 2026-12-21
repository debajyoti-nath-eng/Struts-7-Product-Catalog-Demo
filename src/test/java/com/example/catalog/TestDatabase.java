package com.example.catalog;

import com.example.catalog.config.AppContext;
import com.example.catalog.config.DataSeeder;
import com.example.catalog.config.Database;
import jakarta.persistence.EntityManagerFactory;

import java.util.UUID;

/** Test helper: a private, seeded in-memory H2 database per call. */
public final class TestDatabase {

    private TestDatabase() {
    }

    /** @return a new factory on an empty private H2 database, with the sample data loaded */
    public static EntityManagerFactory seeded() {
        EntityManagerFactory emf = Database.createForUrl(
                "jdbc:h2:mem:test-" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1");
        DataSeeder.seedIfEmpty(emf);
        return emf;
    }

    /** Starts the {@link AppContext} (used by actions) on a fresh seeded database. */
    public static AppContext startAppContext() {
        return AppContext.start(seeded());
    }
}
