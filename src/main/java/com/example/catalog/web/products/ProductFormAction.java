package com.example.catalog.web.products;

import com.example.catalog.model.Category;
import com.example.catalog.model.Product;
import com.example.catalog.service.CategoryService;
import com.example.catalog.service.ProductService;
import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.Preparable;
import org.apache.struts2.action.UploadedFilesAware;
import org.apache.struts2.dispatcher.multipart.UploadedFile;
import org.apache.struts2.interceptor.httpmethod.HttpPost;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;

/**
 * Create and edit form for products. One class, two mappings in {@code struts.xml}:
 * <ul>
 *   <li>{@code GET /products/edit[?id=..]} runs {@link #input()} (excluded from validation) and shows the
 *       form, empty or filled in.</li>
 *   <li>{@code POST /products/save} runs {@link #save()} behind the {@code catalogSecureStack}: CSRF token
 *       check, multipart file upload, parameter binding with type conversion, XML validation
 *       ({@code ProductFormAction-save-validation.xml}) plus {@link #validateSave()}, then the workflow
 *       interceptor returns {@code input} if there are errors. On success it redirects (post/redirect/get)
 *       and the {@code store} interceptor carries the action message over as a flash message.</li>
 * </ul>
 */
public class ProductFormAction extends CatalogActionSupport implements Preparable, UploadedFilesAware {

    private Long id;
    private Product product;
    private Long categoryId;
    private boolean removeImage;
    /** Not a bean property on purpose: the upload arrives through {@link #withUploadedFiles(List)} only. */
    private UploadedFile uploadedImage;

    private List<Category> categories;

    public ProductFormAction() {
    }

    ProductFormAction(ProductService productService, CategoryService categoryService) {
        super(productService, categoryService);
    }

    /** Runs before parameters are bound (the {@code prepare} interceptor): the category drop-down needs them. */
    @Override
    public void prepare() {
        categories = categoryService().findAll();
    }

    /** @return {@code input}, the form */
    @Override
    public String input() {
        if (id != null) {
            product = productService().findById(id);
            categoryId = product.getCategory().getId();
        } else {
            product = new Product();
            product.setActive(true);
        }
        return INPUT;
    }

    /**
     * Programmatic validation that XML cannot express: the SKU must be unique. Called by the
     * {@code validation} interceptor after the XML validators, because the method is {@code save}.
     */
    public void validateSave() {
        if (product != null && product.getSku() != null && !hasFieldErrors("product.sku")
                && productService().skuTaken(product.getSku(), product.getId())) {
            addFieldError("product.sku", getText("product.sku.taken", new String[] {product.getSku().getValue()}));
        }
    }

    private boolean hasFieldErrors(String field) {
        return getFieldErrors().containsKey(field);
    }

    /** @return {@code success}, which redirects to the product page. POST only. */
    @HttpPost
    public String save() {
        boolean isNew = product.getId() == null;
        Product saved = isNew
                ? productService().create(product, categoryId)
                : productService().update(product, categoryId);
        if (uploadedImage != null) {
            try (InputStream in = uploadedImage.getInputStream()) {
                productService().saveImage(saved.getId(), uploadedImage.getContentType(), uploadedImage.getOriginalName(),
                        in.readAllBytes());
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        } else if (removeImage) {
            productService().removeImage(saved.getId());
        }
        product = saved;
        addActionMessage(getText(isNew ? "product.created" : "product.updated", new String[] {saved.getName()}));
        return SUCCESS;
    }

    /**
     * Called by the {@code actionFileUpload} interceptor with the files that passed its checks
     * (allowed types, extensions and size, configured in {@code struts.xml}). Rejected files never get here;
     * the interceptor adds a field error for them instead.
     */
    @Override
    public void withUploadedFiles(List<UploadedFile> uploadedFiles) {
        uploadedImage = uploadedFiles.stream()
                .filter(f -> "image".equals(f.getInputName()))
                .findFirst()
                .orElse(null);
    }

    public Long getId() {
        return id;
    }

    @StrutsParameter
    public void setId(Long id) {
        this.id = id;
    }

    /** {@code depth = 1} lets the form bind {@code product.name}, {@code product.price}, ... but nothing deeper. */
    @StrutsParameter(depth = 1)
    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    @StrutsParameter
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public boolean isRemoveImage() {
        return removeImage;
    }

    @StrutsParameter
    public void setRemoveImage(boolean removeImage) {
        this.removeImage = removeImage;
    }

    public List<Category> getCategories() {
        return categories;
    }
}
