package com.example.catalog.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** Starts the persistence layer (and loads seed data) when the web application starts; closes it on stop. */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOG = LogManager.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent event) {
        String profile = Database.profile();
        AppContext context = AppContext.start(Database.create());
        int seeded = DataSeeder.seedIfEmpty(context.entityManagerFactory());
        LOG.info("Catalog started with database profile '{}' ({} sample products loaded)", profile, seeded);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        AppContext.stop();
    }
}
