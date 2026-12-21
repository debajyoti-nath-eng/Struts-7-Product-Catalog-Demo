package com.example.catalog.web;

import com.example.catalog.config.AppContext;
import com.example.catalog.service.CategoryService;
import com.example.catalog.service.ProductService;
import org.apache.struts2.ActionSupport;

/**
 * Base class of the catalog actions: {@link ActionSupport} (i18n {@code getText}, field/action errors and
 * messages, {@code validate()}) plus access to the services.
 *
 * <p>Struts instantiates actions with the no-argument constructor, which takes the services from
 * {@link AppContext}; tests can pass their own.
 */
public abstract class CatalogActionSupport extends ActionSupport {

    private final transient ProductService productService;
    private final transient CategoryService categoryService;

    protected CatalogActionSupport() {
        this(AppContext.products(), AppContext.categories());
    }

    protected CatalogActionSupport(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    protected ProductService productService() {
        return productService;
    }

    protected CategoryService categoryService() {
        return categoryService;
    }
}
