package com.example.catalog.web.products;

import com.example.catalog.model.ProductImage;
import com.example.catalog.service.NotFoundException;
import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

import java.io.ByteArrayInputStream;
import java.io.InputStream;

/**
 * {@code GET /products/image?id=..}: streams a product picture with the {@code stream} result type, which
 * reads {@link #getImageStream()}, {@link #getContentType()} and {@link #getContentLength()}.
 */
public class ProductImageAction extends CatalogActionSupport {

    private long id;
    private ProductImage image;

    @Override
    public String execute() {
        image = productService().findImage(id).orElseThrow(() -> new NotFoundException("Image of product", id));
        return SUCCESS;
    }

    @StrutsParameter
    public void setId(long id) {
        this.id = id;
    }

    public long getId() {
        return id;
    }

    public InputStream getImageStream() {
        return new ByteArrayInputStream(image.getData());
    }

    public String getContentType() {
        return image.getContentType();
    }

    public long getContentLength() {
        return image.getData().length;
    }
}
