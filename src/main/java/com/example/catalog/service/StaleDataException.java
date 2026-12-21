package com.example.catalog.service;

import java.io.Serial;

/**
 * Thrown when a form was based on an older version of a product than the one in the database (optimistic
 * locking). {@code struts.xml} maps it to the {@code stale} global result.
 */
public class StaleDataException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public StaleDataException(String message) {
        super(message);
    }
}
