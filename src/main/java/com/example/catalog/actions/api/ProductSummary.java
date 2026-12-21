package com.example.catalog.actions.api;

import com.example.catalog.model.Product;

import java.math.BigDecimal;

/**
 * The JSON shape of a product in {@code /api/products}: a flat bean, so the JSON plugin never walks into
 * entity associations.
 */
public class ProductSummary {

    private final Long id;
    private final String sku;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private final int quantity;
    private final boolean active;

    public ProductSummary(Product p) {
        this.id = p.getId();
        this.sku = p.getSku().getValue();
        this.name = p.getName();
        this.category = p.getCategory().getName();
        this.price = p.getPrice();
        this.quantity = p.getQuantity();
        this.active = p.isActive();
    }

    public Long getId() {
        return id;
    }

    public String getSku() {
        return sku;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    public boolean isActive() {
        return active;
    }
}
