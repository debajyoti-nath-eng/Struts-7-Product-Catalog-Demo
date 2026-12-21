package com.example.catalog.service;

import com.example.catalog.model.Category;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Category use cases. */
public class CategoryService {

    private final EntityManagerFactory emf;

    public CategoryService(EntityManagerFactory emf) {
        this.emf = Objects.requireNonNull(emf);
    }

    /** @return all categories by name */
    public List<Category> findAll() {
        return emf.callInTransaction(em ->
                em.createQuery("select c from Category c order by c.name", Category.class).getResultList());
    }

    /**
     * @param id category id
     * @return the category
     * @throws NotFoundException if there is no such category
     */
    public Category findById(long id) {
        return emf.callInTransaction(em -> {
            Category category = em.find(Category.class, id);
            if (category == null) {
                throw new NotFoundException("Category", id);
            }
            return category;
        });
    }

    /**
     * @param name a category name
     * @return true if a category with this name exists (case-insensitive)
     */
    public boolean nameTaken(String name) {
        return emf.callInTransaction(em -> em.createQuery(
                        "select count(c) from Category c where lower(c.name) = :name", Long.class)
                .setParameter("name", name.trim().toLowerCase(Locale.ROOT))
                .getSingleResult() > 0);
    }

    /**
     * Creates a category.
     *
     * @param name        unique name
     * @param description optional description
     * @return the saved category
     */
    public Category create(String name, String description) {
        Category category = new Category(name.trim(),
                description == null || description.isBlank() ? null : description.trim());
        emf.runInTransaction(em -> em.persist(category));
        return category;
    }

    /**
     * Deletes a category that has no products.
     *
     * @param id category id
     * @return the deleted category's name
     * @throws NotFoundException      if there is no such category
     * @throws CategoryInUseException if products still belong to it
     */
    public String delete(long id) {
        return emf.callInTransaction(em -> {
            Category category = em.find(Category.class, id);
            if (category == null) {
                throw new NotFoundException("Category", id);
            }
            long products = em.createQuery(
                            "select count(p) from Product p where p.category.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (products > 0) {
                throw new CategoryInUseException(category.getName(), products);
            }
            em.remove(category);
            return category.getName();
        });
    }
}
