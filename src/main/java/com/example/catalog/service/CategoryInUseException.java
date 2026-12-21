package com.example.catalog.service;

import java.io.Serial;

/** Thrown when deleting a category that still has products; the action turns it into an error message. */
public class CategoryInUseException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    private final long productCount;

    public CategoryInUseException(String name, long productCount) {
        super("Category " + name + " still has " + productCount + " products");
        this.productCount = productCount;
    }

    public long getProductCount() {
        return productCount;
    }
}
