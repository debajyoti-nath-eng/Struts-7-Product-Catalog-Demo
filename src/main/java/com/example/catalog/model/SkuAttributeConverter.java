package com.example.catalog.model;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/** Stores a {@link Sku} as its string value. Applied to every {@code Sku} attribute automatically. */
@Converter(autoApply = true)
public class SkuAttributeConverter implements AttributeConverter<Sku, String> {

    @Override
    public String convertToDatabaseColumn(Sku sku) {
        return sku == null ? null : sku.getValue();
    }

    @Override
    public Sku convertToEntityAttribute(String value) {
        return value == null ? null : Sku.of(value);
    }
}
