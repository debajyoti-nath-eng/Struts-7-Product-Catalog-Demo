package com.example.catalog.model;

import java.io.Serial;
import java.io.Serializable;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Stock keeping unit, a small value object such as {@code ELE-1001}: three letters, a dash and four digits.
 *
 * <p>It exists to show two kinds of conversion:
 * <ul>
 *   <li>Struts type conversion: {@link com.example.catalog.web.conversion.SkuConverter} turns the request
 *       parameter {@code product.sku} into a {@code Sku} and back (registered in
 *       {@code struts-conversion.properties}).</li>
 *   <li>Jakarta Persistence attribute conversion: {@link SkuAttributeConverter} stores it as a VARCHAR.</li>
 * </ul>
 * It is a class with a bean getter rather than a record so that OGNL and the JSON plugin can read it.
 */
public final class Sku implements Serializable, Comparable<Sku> {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Three letters, a dash, four digits. */
    public static final Pattern PATTERN = Pattern.compile("[A-Z]{3}-\\d{4}");

    private final String value;

    private Sku(String value) {
        this.value = value;
    }

    /**
     * Parses and normalises a SKU (trimmed, upper case).
     *
     * @param text the raw text, for example {@code " ele-1001 "}
     * @return the SKU
     * @throws IllegalArgumentException if the text does not match {@link #PATTERN}
     */
    public static Sku of(String text) {
        if (text == null) {
            throw new IllegalArgumentException("SKU must not be null");
        }
        String normalised = text.trim().toUpperCase(Locale.ROOT);
        if (!PATTERN.matcher(normalised).matches()) {
            throw new IllegalArgumentException("Invalid SKU: " + text);
        }
        return new Sku(normalised);
    }

    public String getValue() {
        return value;
    }

    @Override
    public int compareTo(Sku other) {
        return value.compareTo(other.value);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || (o instanceof Sku other && value.equals(other.value));
    }

    @Override
    public int hashCode() {
        return Objects.hash(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
