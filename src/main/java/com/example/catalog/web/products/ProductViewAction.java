package com.example.catalog.web.products;

import com.example.catalog.model.Product;
import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

/**
 * {@code GET /products/view?id=..}: product details. An unknown id throws
 * {@link com.example.catalog.service.NotFoundException}, which the global exception mapping turns into the
 * 404 page.
 */
public class ProductViewAction extends CatalogActionSupport {

    private long id;
    private Product product;

    @Override
    public String execute() {
        product = productService().findById(id);
        return SUCCESS;
    }

    public long getId() {
        return id;
    }

    @StrutsParameter
    public void setId(long id) {
        this.id = id;
    }

    public Product getProduct() {
        return product;
    }
}
