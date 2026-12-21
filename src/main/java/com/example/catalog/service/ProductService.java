package com.example.catalog.service;

import com.example.catalog.model.Category;
import com.example.catalog.model.Product;
import com.example.catalog.model.ProductImage;
import com.example.catalog.model.Sku;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Product use cases on top of Jakarta Persistence. Every method runs in its own transaction
 * ({@link EntityManagerFactory#callInTransaction}, new in Jakarta Persistence 3.2), and returns detached
 * entities whose category is already fetched, so JSPs can read {@code product.category.name} safely.
 */
public class ProductService {

    private final EntityManagerFactory emf;

    public ProductService(EntityManagerFactory emf) {
        this.emf = Objects.requireNonNull(emf);
    }

    /**
     * Searches products with the Criteria API: text filter, category filter, whitelisted sort and paging.
     *
     * @param query the criteria
     * @return the requested page
     */
    public Page<Product> search(ProductQuery query) {
        return emf.callInTransaction(em -> {
            CriteriaBuilder cb = em.getCriteriaBuilder();

            CriteriaQuery<Long> count = cb.createQuery(Long.class);
            Root<Product> countRoot = count.from(Product.class);
            count.select(cb.count(countRoot)).where(filters(cb, countRoot, query));
            long total = em.createQuery(count).getSingleResult();

            CriteriaQuery<Product> select = cb.createQuery(Product.class);
            Root<Product> root = select.from(Product.class);
            root.fetch("category");
            Expression<?> sortBy = root.get(query.sort());
            select.select(root)
                    .where(filters(cb, root, query))
                    .orderBy(query.ascending() ? cb.asc(sortBy) : cb.desc(sortBy), cb.asc(root.get("id")));

            // Ask for the last page that exists if the requested page is past the end
            int lastPage = Math.max(1, (int) ((total + query.size() - 1) / query.size()));
            int pageNumber = Math.min(query.page(), lastPage);
            List<Product> content = em.createQuery(select)
                    .setFirstResult((pageNumber - 1) * query.size())
                    .setMaxResults(query.size())
                    .getResultList();
            return new Page<>(content, pageNumber, query.size(), total);
        });
    }

    private static Predicate[] filters(CriteriaBuilder cb, Root<Product> root, ProductQuery query) {
        List<Predicate> predicates = new ArrayList<>();
        if (!query.text().isEmpty()) {
            String pattern = query.likePattern();
            predicates.add(cb.or(
                    cb.like(cb.lower(root.get("name")), pattern, '\\'),
                    cb.like(cb.lower(root.get("sku").as(String.class)), pattern, '\\')));
        }
        if (query.categoryId() != null) {
            predicates.add(cb.equal(root.get("category").get("id"), query.categoryId()));
        }
        return predicates.toArray(Predicate[]::new);
    }

    /**
     * @param id product id
     * @return the product with its category
     * @throws NotFoundException if there is no such product
     */
    public Product findById(long id) {
        return emf.callInTransaction(em -> em.createQuery(
                        "select p from Product p join fetch p.category where p.id = :id", Product.class)
                .setParameter("id", id)
                .getResultStream()
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Product", id)));
    }

    /**
     * @param sku       the SKU to look for
     * @param excludeId a product id to ignore (the one being edited), may be null
     * @return true if another product already uses the SKU
     */
    public boolean skuTaken(Sku sku, Long excludeId) {
        return emf.callInTransaction(em -> em.createQuery(
                        "select count(p) from Product p where p.sku = :sku and (:id is null or p.id <> :id)",
                        Long.class)
                .setParameter("sku", sku)
                .setParameter("id", excludeId)
                .getSingleResult() > 0);
    }

    /**
     * Creates a product.
     *
     * @param product    the new product (id must be null)
     * @param categoryId its category
     * @return the saved product with its id
     */
    public Product create(Product product, long categoryId) {
        if (product.getId() != null) {
            throw new IllegalArgumentException("A new product must not have an id");
        }
        return emf.callInTransaction(em -> {
            product.setCategory(category(em, categoryId));
            product.setVersion(null);
            em.persist(product);
            return product;
        });
    }

    /**
     * Updates the editable fields of a product, checking the version the form was based on.
     *
     * @param changes    the edited values (id and version identify what was edited)
     * @param categoryId the new category
     * @return the updated product
     * @throws NotFoundException   if the product was deleted meanwhile
     * @throws StaleDataException if someone else saved the product after the form was opened
     */
    public Product update(Product changes, long categoryId) {
        return emf.callInTransaction(em -> {
            Product current = em.find(Product.class, changes.getId());
            if (current == null) {
                throw new NotFoundException("Product", changes.getId());
            }
            if (changes.getVersion() != null && !changes.getVersion().equals(current.getVersion())) {
                throw new StaleDataException("Product " + current.getId() + " was changed by someone else");
            }
            current.setSku(changes.getSku());
            current.setName(changes.getName());
            current.setDescription(changes.getDescription());
            current.setPrice(changes.getPrice());
            current.setQuantity(changes.getQuantity());
            current.setReleaseDate(changes.getReleaseDate());
            current.setActive(changes.isActive());
            current.setCategory(category(em, categoryId));
            em.flush();
            return current;
        });
    }

    /**
     * Deletes a product and its image.
     *
     * @param id product id
     * @return the deleted product's name, for the flash message
     * @throws NotFoundException if there is no such product
     */
    public String delete(long id) {
        return emf.callInTransaction(em -> {
            Product product = em.find(Product.class, id);
            if (product == null) {
                throw new NotFoundException("Product", id);
            }
            ProductImage image = em.find(ProductImage.class, id);
            if (image != null) {
                em.remove(image);
            }
            em.remove(product);
            return product.getName();
        });
    }

    /**
     * Stores (or replaces) the picture of a product.
     *
     * @param productId   product id
     * @param contentType MIME type, already checked by the upload interceptor
     * @param fileName    original file name
     * @param data        the bytes
     */
    public void saveImage(long productId, String contentType, String fileName, byte[] data) {
        emf.runInTransaction(em -> {
            Product product = em.find(Product.class, productId);
            if (product == null) {
                throw new NotFoundException("Product", productId);
            }
            ProductImage image = em.find(ProductImage.class, productId);
            if (image == null) {
                em.persist(new ProductImage(productId, contentType, fileName, data));
            } else {
                image.setContentType(contentType);
                image.setFileName(fileName);
                image.setData(data);
            }
            product.setImageContentType(contentType);
        });
    }

    /** Removes the picture of a product, if it has one. */
    public void removeImage(long productId) {
        emf.runInTransaction(em -> {
            ProductImage image = em.find(ProductImage.class, productId);
            if (image != null) {
                em.remove(image);
            }
            Product product = em.find(Product.class, productId);
            if (product != null) {
                product.setImageContentType(null);
            }
        });
    }

    /**
     * @param productId product id
     * @return the picture, if the product has one
     */
    public Optional<ProductImage> findImage(long productId) {
        return emf.callInTransaction(em -> {
            ProductImage image = em.find(ProductImage.class, productId);
            if (image != null) {
                image.getData(); // load the lazy bytes inside the transaction
            }
            return Optional.ofNullable(image);
        });
    }

    /** @return product count, units and stock value per category (categories without products included) */
    public List<CategoryStat> statsByCategory() {
        return emf.callInTransaction(em -> em.createQuery("""
                        select new com.example.catalog.service.CategoryStat(
                            c.id, c.name, count(p), coalesce(sum(p.quantity), 0L), sum(p.price * p.quantity))
                        from Category c left join Product p on p.category = c
                        group by c.id, c.name
                        order by c.name""", CategoryStat.class)
                .getResultList());
    }

    /** @return number of products */
    public long count() {
        return emf.callInTransaction(em ->
                em.createQuery("select count(p) from Product p", Long.class).getSingleResult());
    }

    /** @return number of products with quantity below the threshold */
    public long countLowStock(int threshold) {
        return emf.callInTransaction(em -> em.createQuery(
                        "select count(p) from Product p where p.quantity < :t", Long.class)
                .setParameter("t", threshold)
                .getSingleResult());
    }

    /** @return the total stock value over all products */
    public BigDecimal totalStockValue() {
        return emf.callInTransaction(em -> {
            BigDecimal value = em.createQuery("select sum(p.price * p.quantity) from Product p", BigDecimal.class)
                    .getSingleResult();
            return value == null ? BigDecimal.ZERO : value;
        });
    }

    private static Category category(EntityManager em, long categoryId) {
        Category category = em.find(Category.class, categoryId);
        if (category == null) {
            throw new NotFoundException("Category", categoryId);
        }
        return category;
    }
}
