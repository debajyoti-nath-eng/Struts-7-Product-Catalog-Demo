package com.example.catalog.web.products;

import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.interceptor.httpmethod.HttpPost;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

/**
 * {@code POST /products/delete}: deletes a product, then redirects to the list with a flash message.
 * The {@code catalogSecureStack} requires a valid CSRF token, and {@link HttpPost} makes the {@code httpMethod}
 * interceptor refuse any other HTTP method (it returns the {@code bad-request} global result).
 */
@HttpPost
public class ProductDeleteAction extends CatalogActionSupport {

    private long id;

    @Override
    public String execute() {
        String name = productService().delete(id);
        addActionMessage(getText("product.deleted", new String[] {name}));
        return SUCCESS;
    }

    public long getId() {
        return id;
    }

    @StrutsParameter
    public void setId(long id) {
        this.id = id;
    }
}
