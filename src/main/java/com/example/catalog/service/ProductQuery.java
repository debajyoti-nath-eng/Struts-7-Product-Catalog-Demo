package com.example.catalog.service;

import java.util.Locale;
import java.util.Set;

/**
 * Search, filter, sort and paging criteria for {@link ProductService#search(ProductQuery)}.
 *
 * @param text       free text matched against name and SKU (case-insensitive), may be blank
 * @param categoryId only products of this category, may be null
 * @param page       1-based page number
 * @param size       page size (1..100)
 * @param sort       one of {@link #SORTABLE}, anything else falls back to {@code name}
 * @param ascending  sort direction
 */
public record ProductQuery(String text, Long categoryId, int page, int size, String sort, boolean ascending) {

    /** Properties the UI may sort by: a whitelist, so a request can never inject a property name. */
    public static final Set<String> SORTABLE = Set.of("name", "sku", "price", "quantity", "releaseDate");

    public ProductQuery {
        text = text == null ? "" : text.trim();
        page = Math.max(1, page);
        size = Math.clamp(size, 1, 100);
        sort = sort != null && SORTABLE.contains(sort) ? sort : "name";
    }

    /** @return the first page of all products, 10 per page, by name */
    public static ProductQuery all() {
        return new ProductQuery("", null, 1, 10, "name", true);
    }

    /** @return the search text in lower case, wrapped for a LIKE match, with LIKE wildcards escaped */
    String likePattern() {
        String escaped = text.toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
        return "%" + escaped + "%";
    }
}
