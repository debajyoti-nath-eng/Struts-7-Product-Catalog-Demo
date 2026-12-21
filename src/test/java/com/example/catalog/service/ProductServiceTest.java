package com.example.catalog.service;

import com.example.catalog.TestDatabase;
import com.example.catalog.model.Product;
import com.example.catalog.model.ProductImage;
import com.example.catalog.model.Sku;
import jakarta.persistence.EntityManagerFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductServiceTest {

    private EntityManagerFactory emf;
    private ProductService products;
    private CategoryService categories;

    @BeforeEach
    void setUp() {
        emf = TestDatabase.seeded();
        products = new ProductService(emf);
        categories = new CategoryService(emf);
    }

    @AfterEach
    void tearDown() {
        emf.close();
    }

    private long categoryId(String name) {
        return categories.findAll().stream().filter(c -> c.getName().equals(name)).findFirst().orElseThrow().getId();
    }

    private static Product newProduct(String sku, String name) {
        Product p = new Product();
        p.setSku(Sku.of(sku));
        p.setName(name);
        p.setPrice(new BigDecimal("10.00"));
        p.setQuantity(5);
        p.setReleaseDate(LocalDate.of(2026, 1, 1));
        return p;
    }

    @Nested
    @DisplayName("search")
    class Search {

        @Test
        void firstPageOfAllProductsSortedByName() {
            Page<Product> page = products.search(ProductQuery.all());

            assertEquals(33, page.getTotalElements());
            assertEquals(4, page.getTotalPages());
            assertEquals(10, page.getContent().size());
            assertEquals("1000-Piece Puzzle", page.getContent().getFirst().getName());
            assertNotNull(page.getContent().getFirst().getCategory().getName(), "category is fetched");
        }

        @ParameterizedTest(name = "\"{0}\" finds {1}")
        @CsvSource({"keyboard, 1", "ELE-, 8", "ele-1003, 1", "  NOTEBOOK , 1", "zzz, 0", "chef, 1"})
        void textMatchesNameOrSkuIgnoringCase(String text, int expected) {
            assertEquals(expected, products.search(new ProductQuery(text, null, 1, 50, "name", true)).getTotalElements());
        }

        @Test
        void likeWildcardsInTheSearchTextAreLiteral() {
            assertEquals(0, products.search(new ProductQuery("%", null, 1, 10, "name", true)).getTotalElements());
            assertEquals(0, products.search(new ProductQuery("_", null, 1, 10, "name", true)).getTotalElements());
        }

        @Test
        void filtersByCategory() {
            Page<Product> page = products.search(new ProductQuery("", categoryId("Books"), 1, 50, "name", true));

            assertEquals(6, page.getTotalElements());
            assertTrue(page.getContent().stream().allMatch(p -> p.getCategory().getName().equals("Books")));
        }

        @Test
        void sortsByPriceDescending() {
            List<Product> content = products.search(new ProductQuery("", null, 1, 3, "price", false)).getContent();

            assertEquals(List.of("Standing Desk", "Espresso Machine", "Ergonomic Office Chair"),
                    content.stream().map(Product::getName).toList());
        }

        @Test
        void unknownSortPropertyFallsBackToName() {
            ProductQuery query = new ProductQuery("", null, 1, 10, "category.secret; drop table", true);

            assertEquals("name", query.sort());
            assertEquals("1000-Piece Puzzle", products.search(query).getContent().getFirst().getName());
        }

        @Test
        void pagePastTheEndReturnsTheLastPage() {
            Page<Product> page = products.search(new ProductQuery("", null, 99, 10, "name", true));

            assertEquals(4, page.getNumber());
            assertEquals(3, page.getContent().size());
            assertEquals(31, page.getFirstElement());
            assertEquals(33, page.getLastElement());
        }
    }

    @Test
    void findByIdThrowsNotFoundForUnknownIds() {
        assertThrows(NotFoundException.class, () -> products.findById(9999));
    }

    @Test
    void createsAndDetectsDuplicateSku() {
        Product created = products.create(newProduct("NEW-0001", "New thing"), categoryId("Office"));

        assertNotNull(created.getId());
        assertEquals(0L, created.getVersion());
        assertTrue(products.skuTaken(Sku.of("new-0001"), null));
        assertFalse(products.skuTaken(Sku.of("NEW-0001"), created.getId()), "own SKU is not a duplicate");
        assertEquals(34, products.count());
    }

    @Test
    void updatesFieldsAndIncrementsVersion() {
        Product current = products.findById(1);
        Product changes = newProduct("ELE-1001", "Renamed headphones");
        changes.setId(current.getId());
        changes.setVersion(current.getVersion());

        Product updated = products.update(changes, categoryId("Office"));

        assertEquals("Renamed headphones", updated.getName());
        assertEquals(current.getVersion() + 1, updated.getVersion());
        assertEquals("Office", products.findById(1).getCategory().getName());
    }

    @Test
    void rejectsAnUpdateBasedOnAnOldVersion() {
        Product changes = newProduct("ELE-1001", "Stale edit");
        changes.setId(1L);
        changes.setVersion(42L);

        assertThrows(StaleDataException.class, () -> products.update(changes, categoryId("Electronics")));
    }

    @Test
    void storesReplacesAndRemovesImages() {
        products.saveImage(2, "image/png", "a.png", new byte[] {1, 2, 3});
        products.saveImage(2, "image/jpeg", "b.jpg", new byte[] {4, 5});

        Optional<ProductImage> image = products.findImage(2);
        assertTrue(image.isPresent());
        assertEquals("image/jpeg", image.get().getContentType());
        assertArrayEquals(new byte[] {4, 5}, image.get().getData());
        assertTrue(products.findById(2).isHasImage());

        products.removeImage(2);
        assertTrue(products.findImage(2).isEmpty());
        assertFalse(products.findById(2).isHasImage());
    }

    @Test
    void deleteRemovesProductAndImage() {
        products.saveImage(3, "image/png", "a.png", new byte[] {1});

        assertEquals("Mechanical Keyboard", products.delete(3));
        assertThrows(NotFoundException.class, () -> products.findById(3));
        assertTrue(products.findImage(3).isEmpty());
        assertThrows(NotFoundException.class, () -> products.delete(3));
    }

    @Test
    void statisticsPerCategory() {
        categories.create("Empty", null);

        List<CategoryStat> stats = products.statsByCategory();

        assertEquals(7, stats.size());
        CategoryStat books = stats.stream().filter(s -> s.getCategory().equals("Books")).findFirst().orElseThrow();
        assertEquals(6, books.getProducts());
        assertEquals(124, books.getUnits());
        assertEquals(0, new BigDecimal("5873.40").compareTo(books.getStockValue()));
        CategoryStat empty = stats.stream().filter(s -> s.getCategory().equals("Empty")).findFirst().orElseThrow();
        assertEquals(0, empty.getProducts());
        assertEquals(BigDecimal.ZERO, empty.getStockValue());
        assertEquals(0, products.totalStockValue().compareTo(
                stats.stream().map(CategoryStat::getStockValue).reduce(BigDecimal.ZERO, BigDecimal::add)));
    }

    @Test
    void countsLowStock() {
        assertEquals(10, products.countLowStock(10));
    }
}
