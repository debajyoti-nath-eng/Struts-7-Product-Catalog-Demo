package com.example.catalog.config;

import com.example.catalog.service.CategoryService;
import com.example.catalog.service.ProductService;
import jakarta.persistence.EntityManagerFactory;

/**
 * The application's few singletons: the {@link EntityManagerFactory} and the services built on it.
 *
 * <p>Struts creates a new action instance per request through its {@code ObjectFactory}; actions take their
 * services from here (or through a constructor in tests). A real application might use the Struts Spring or
 * CDI plugin for this instead; a plain holder keeps the demo small.
 */
public final class AppContext {

    private static volatile AppContext current;

    private final EntityManagerFactory emf;
    private final ProductService productService;
    private final CategoryService categoryService;

    private AppContext(EntityManagerFactory emf) {
        this.emf = emf;
        this.productService = new ProductService(emf);
        this.categoryService = new CategoryService(emf);
    }

    /**
     * Installs a context built on the given factory, closing any previous one.
     *
     * @param emf the factory
     * @return the new context
     */
    public static synchronized AppContext start(EntityManagerFactory emf) {
        stop();
        current = new AppContext(emf);
        return current;
    }

    /** Closes the factory of the current context, if any. */
    public static synchronized void stop() {
        if (current != null) {
            current.emf.close();
            current = null;
        }
    }

    /** @return the current context */
    public static AppContext get() {
        AppContext context = current;
        if (context == null) {
            throw new IllegalStateException("AppContext has not been started");
        }
        return context;
    }

    public static ProductService products() {
        return get().productService;
    }

    public static CategoryService categories() {
        return get().categoryService;
    }

    public EntityManagerFactory entityManagerFactory() {
        return emf;
    }
}
