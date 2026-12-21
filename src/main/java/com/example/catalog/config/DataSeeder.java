package com.example.catalog.config;

import com.example.catalog.model.Category;
import com.example.catalog.model.Product;
import com.example.catalog.model.Sku;
import jakarta.persistence.EntityManagerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Loads sample categories and products into an empty database (enough of them to show paging). */
public final class DataSeeder {

    private DataSeeder() {
    }

    private record Seed(String sku, String name, String price, int quantity, String released, String description) {
    }

    private static final Map<String, String> CATEGORIES = new LinkedHashMap<>();
    private static final Map<String, List<Seed>> PRODUCTS = new LinkedHashMap<>();

    static {
        CATEGORIES.put("Electronics", "Gadgets, audio and computing");
        CATEGORIES.put("Books", "Printed books and e-books");
        CATEGORIES.put("Home & Kitchen", "Cookware, appliances and furniture");
        CATEGORIES.put("Sports & Outdoors", "Fitness, camping and cycling gear");
        CATEGORIES.put("Toys & Games", "Board games, puzzles and toys");
        CATEGORIES.put("Office", "Stationery and office furniture");

        PRODUCTS.put("Electronics", List.of(
                new Seed("ELE-1001", "Noise-Cancelling Headphones", "199.99", 42, "2026-03-14",
                        "Over-ear wireless headphones with 40 h battery life."),
                new Seed("ELE-1002", "4K Action Camera", "249.00", 17, "2026-05-02",
                        "Waterproof to 10 m, image stabilisation, 4K at 60 fps."),
                new Seed("ELE-1003", "Mechanical Keyboard", "129.50", 63, "2025-11-20",
                        "Hot-swappable switches, aluminium frame, USB-C."),
                new Seed("ELE-1004", "27\" QHD Monitor", "329.00", 8, "2026-01-09",
                        "IPS panel, 165 Hz, height-adjustable stand."),
                new Seed("ELE-1005", "Portable SSD 2 TB", "159.90", 120, "2025-09-30",
                        "USB 3.2 Gen 2, up to 1050 MB/s."),
                new Seed("ELE-1006", "Smart Speaker", "89.00", 4, "2026-07-18",
                        "Room-filling sound with voice assistant."),
                new Seed("ELE-1007", "Wireless Mouse", "39.99", 210, "2024-04-11",
                        "Silent clicks, 70-day battery."),
                new Seed("ELE-1008", "USB-C Docking Station", "179.00", 25, "2026-02-27",
                        "Two displays, 100 W power delivery, Ethernet.")));
        PRODUCTS.put("Books", List.of(
                new Seed("BOK-2001", "Modern Java in Action", "49.99", 30, "2024-10-01",
                        "Streams, records, pattern matching and virtual threads."),
                new Seed("BOK-2002", "Designing Data-Intensive Applications", "54.00", 22, "2025-03-15",
                        "The big ideas behind reliable, scalable systems."),
                new Seed("BOK-2003", "Clean Architecture", "37.50", 0, "2023-06-20",
                        "A craftsman's guide to software structure."),
                new Seed("BOK-2004", "The Pragmatic Programmer", "44.95", 51, "2024-01-12",
                        "20th anniversary edition."),
                new Seed("BOK-2005", "Jakarta EE Cookbook", "39.00", 12, "2026-04-04",
                        "Recipes for Jakarta EE 11 applications."),
                new Seed("BOK-2006", "Refactoring", "47.25", 9, "2023-11-30",
                        "Improving the design of existing code.")));
        PRODUCTS.put("Home & Kitchen", List.of(
                new Seed("HOM-3001", "Cast Iron Skillet 28 cm", "34.90", 75, "2025-08-08",
                        "Pre-seasoned, oven safe."),
                new Seed("HOM-3002", "Espresso Machine", "449.00", 6, "2026-06-01",
                        "15-bar pump, steam wand, PID temperature control."),
                new Seed("HOM-3003", "Chef's Knife 20 cm", "79.00", 40, "2025-02-14",
                        "Forged stainless steel."),
                new Seed("HOM-3004", "Air Fryer XL", "119.99", 33, "2026-09-12",
                        "5.5 l basket, eight presets."),
                new Seed("HOM-3005", "Linen Bed Sheet Set", "99.00", 18, "2025-12-01",
                        "Stone-washed European linen."),
                new Seed("HOM-3006", "Robot Vacuum", "299.00", 3, "2026-10-20",
                        "Lidar navigation, auto-empty dock.")));
        PRODUCTS.put("Sports & Outdoors", List.of(
                new Seed("SPO-4001", "Trail Running Shoes", "139.00", 27, "2026-03-03",
                        "Grippy outsole, rock plate."),
                new Seed("SPO-4002", "Two-Person Tent", "229.00", 11, "2025-05-19",
                        "Freestanding, 1.9 kg."),
                new Seed("SPO-4003", "Yoga Mat", "29.99", 140, "2024-09-09",
                        "6 mm, non-slip."),
                new Seed("SPO-4004", "Adjustable Dumbbells", "349.00", 7, "2026-01-25",
                        "2.5 to 24 kg each."),
                new Seed("SPO-4005", "Cycling Helmet", "89.90", 36, "2025-07-07",
                        "MIPS protection, rear light.")));
        PRODUCTS.put("Toys & Games", List.of(
                new Seed("TOY-5001", "Strategy Board Game", "59.00", 24, "2025-10-10",
                        "Two to five players, 90 minutes."),
                new Seed("TOY-5002", "1000-Piece Puzzle", "19.99", 58, "2024-12-02",
                        "Mountain lake panorama."),
                new Seed("TOY-5003", "Building Bricks Set", "89.99", 14, "2026-08-15",
                        "1,200 pieces, space station."),
                new Seed("TOY-5004", "Remote Control Car", "64.50", 2, "2026-11-01",
                        "1:16 scale, 30 km/h.")));
        PRODUCTS.put("Office", List.of(
                new Seed("OFF-6001", "Ergonomic Office Chair", "389.00", 9, "2026-02-02",
                        "Lumbar support, 4D armrests."),
                new Seed("OFF-6002", "Standing Desk", "499.00", 5, "2026-04-22",
                        "Dual motor, memory presets."),
                new Seed("OFF-6003", "Fountain Pen", "24.50", 88, "2024-06-06",
                        "Fine nib, converter included."),
                new Seed("OFF-6004", "Dot Grid Notebook A5", "14.90", 300, "2025-01-15",
                        "160 pages, 100 g/m² paper.")));
    }

    /**
     * Inserts the sample data if there are no categories yet.
     *
     * @param emf the factory
     * @return number of products inserted (0 if the database already had data)
     */
    public static int seedIfEmpty(EntityManagerFactory emf) {
        return emf.callInTransaction(em -> {
            long existing = em.createQuery("select count(c) from Category c", Long.class).getSingleResult();
            if (existing > 0) {
                return 0;
            }
            int inserted = 0;
            for (Map.Entry<String, String> entry : CATEGORIES.entrySet()) {
                Category category = new Category(entry.getKey(), entry.getValue());
                em.persist(category);
                for (Seed seed : PRODUCTS.getOrDefault(entry.getKey(), List.of())) {
                    Product product = new Product();
                    product.setSku(Sku.of(seed.sku()));
                    product.setName(seed.name());
                    product.setDescription(seed.description());
                    product.setCategory(category);
                    product.setPrice(new BigDecimal(seed.price()));
                    product.setQuantity(seed.quantity());
                    product.setReleaseDate(LocalDate.parse(seed.released()));
                    product.setActive(seed.quantity() > 0);
                    em.persist(product);
                    inserted++;
                }
            }
            return inserted;
        });
    }
}
