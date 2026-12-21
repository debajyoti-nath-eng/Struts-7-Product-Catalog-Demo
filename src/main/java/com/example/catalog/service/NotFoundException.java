package com.example.catalog.service;

import java.io.Serial;

/**
 * Thrown when a product or category does not exist. {@code struts.xml} maps it to the {@code notFound}
 * global result (an HTTP 404 page) with a global exception mapping.
 */
public class NotFoundException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public NotFoundException(String what, Object id) {
        super(what + " " + id + " was not found");
    }
}
