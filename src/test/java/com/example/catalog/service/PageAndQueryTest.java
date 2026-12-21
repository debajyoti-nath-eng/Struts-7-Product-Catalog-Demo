package com.example.catalog.service;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageAndQueryTest {

    @Test
    void pageNavigation() {
        Page<String> page = new Page<>(Collections.nCopies(10, "x"), 5, 10, 95);

        assertEquals(10, page.getTotalPages());
        assertTrue(page.isHasPrevious());
        assertTrue(page.isHasNext());
        assertEquals(41, page.getFirstElement());
        assertEquals(50, page.getLastElement());
        assertEquals(List.of(2, 3, 4, 5, 6, 7, 8), page.getPageNumbers());
    }

    @Test
    void pageNumbersStayInRangeAtTheEdges() {
        assertEquals(List.of(1, 2, 3), new Page<>(List.of("x"), 1, 10, 25).getPageNumbers());
        assertEquals(List.of(4, 5, 6, 7, 8, 9, 10), new Page<>(List.of("x"), 10, 10, 100).getPageNumbers());
    }

    @Test
    void emptyPage() {
        Page<String> page = new Page<>(List.of(), 1, 10, 0);

        assertEquals(0, page.getTotalPages());
        assertEquals(0, page.getFirstElement());
        assertFalse(page.isHasNext());
        assertFalse(page.isHasPrevious());
    }

    @Test
    void queryNormalisesItsInput() {
        ProductQuery query = new ProductQuery(null, null, -3, 5000, null, true);

        assertEquals("", query.text());
        assertEquals(1, query.page());
        assertEquals(100, query.size());
        assertEquals("name", query.sort());
    }

    @Test
    void likePatternEscapesWildcards() {
        assertEquals("%50\\%\\_off%", new ProductQuery(" 50%_OFF ", null, 1, 10, "name", true).likePattern());
    }
}
