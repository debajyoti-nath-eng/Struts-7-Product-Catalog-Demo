package com.example.catalog.config;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DatabaseTest {

    @Test
    void profileComesFromSystemPropertyThenEnvironmentThenDefault() {
        assertEquals("postgres", Database.profile(k -> " Postgres ", k -> "h2"));
        assertEquals("postgres", Database.profile(k -> null, k -> "postgres"));
        assertEquals("h2", Database.profile(k -> null, k -> null));
    }

    @Test
    void h2UsesThePersistenceXmlDefaults() {
        assertTrue(Database.settings("h2", k -> null).isEmpty());
    }

    @Test
    void postgresReadsTheConnectionFromTheEnvironment() {
        Map<String, String> env = Map.of("CATALOG_DB_PASSWORD", "from-env",
                "CATALOG_DB_URL", "jdbc:postgresql://db:5432/catalog");

        Map<String, Object> settings = Database.settings("postgres", env::get);

        assertEquals("jdbc:postgresql://db:5432/catalog", settings.get("jakarta.persistence.jdbc.url"));
        assertEquals("testuser", settings.get("jakarta.persistence.jdbc.user"));
        assertEquals("from-env", settings.get("jakarta.persistence.jdbc.password"));
        assertEquals("update", settings.get("jakarta.persistence.schema-generation.database.action"));
    }

    @Test
    void postgresWithoutPasswordFailsFast() {
        assertThrows(IllegalStateException.class, () -> Database.settings("postgres", k -> null));
        assertThrows(IllegalStateException.class, () -> Database.settings("oracle", k -> null));
    }
}
