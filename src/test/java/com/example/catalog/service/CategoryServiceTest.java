package com.example.catalog.service;

import com.example.catalog.TestDatabase;
import com.example.catalog.model.Category;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CategoryServiceTest {

    private EntityManagerFactory emf;
    private CategoryService categories;

    @BeforeEach
    void setUp() {
        emf = TestDatabase.seeded();
        categories = new CategoryService(emf);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    @Test
    void listsSeededCategoriesByName() {
        assertEquals(6, categories.findAll().size());
        assertEquals("Books", categories.findAll().getFirst().getName());
    }

    @Test
    void createsTrimmedCategoryAndDetectsNamesIgnoringCase() {
        Category created = categories.create("  Garden ", "  ");

        assertEquals("Garden", created.getName());
        assertNull(created.getDescription(), "blank description is stored as null");
        assertTrue(categories.nameTaken("GARDEN"));
        assertFalse(categories.nameTaken("Gardening"));
    }

    @Test
    void refusesToDeleteACategoryWithProducts() {
        long books = categories.findAll().getFirst().getId();

        CategoryInUseException e = assertThrows(CategoryInUseException.class, () -> categories.delete(books));
        assertEquals(6, e.getProductCount());
    }

    @Test
    void deletesAnEmptyCategory() {
        Category created = categories.create("Temporary", null);

        assertEquals("Temporary", categories.delete(created.getId()));
        assertThrows(NotFoundException.class, () -> categories.findById(created.getId()));
    }
}
