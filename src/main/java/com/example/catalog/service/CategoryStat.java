package com.example.catalog.service;

import java.math.BigDecimal;

/**
 * Number of products and stock value of one category. Bean getters so the JSON plugin can serialise it.
 */
public class CategoryStat {

    private final Long categoryId;
    private final String category;
    private final long products;
    private final long units;
    private final BigDecimal stockValue;

    public CategoryStat(Long categoryId, String category, long products, long units, BigDecimal stockValue) {
        this.categoryId = categoryId;
        this.category = category;
        this.products = products;
        this.units = units;
        this.stockValue = stockValue == null ? BigDecimal.ZERO : stockValue;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public String getCategory() {
        return category;
    }

    public long getProducts() {
        return products;
    }

    public long getUnits() {
        return units;
    }

    public BigDecimal getStockValue() {
        return stockValue;
    }
}
