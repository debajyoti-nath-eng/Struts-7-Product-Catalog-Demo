package com.example.catalog.actions.api;

import com.example.catalog.model.Product;
import com.example.catalog.service.Page;
import com.example.catalog.service.ProductQuery;
import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.interceptor.httpmethod.HttpGet;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * {@code GET /api/products?q=..&categoryId=..&page=..&size=..}: product search as JSON, rendered by the
 * <b>struts2-json-plugin</b> {@code json} result. The namespace {@code /api} comes from the package name
 * ({@code ...actions.api}) by convention.
 */
public class ProductsAction extends CatalogActionSupport {

    private String q;
    private Long categoryId;
    private int page = 1;
    private int size = 10;
    private Map<String, Object> response;

    @Override
    @HttpGet
    @Action(value = "products",
            results = @Result(type = "json", params = {"root", "response", "noCache", "true"}))
    public String execute() {
        Page<Product> result = productService().search(new ProductQuery(q, categoryId, page, size, "name", true));
        response = new LinkedHashMap<>();
        response.put("page", result.getNumber());
        response.put("size", result.getSize());
        response.put("totalElements", result.getTotalElements());
        response.put("totalPages", result.getTotalPages());
        response.put("items", result.getContent().stream().map(ProductSummary::new).toList());
        return SUCCESS;
    }

    public Map<String, Object> getResponse() {
        return response;
    }

    @StrutsParameter
    public void setQ(String q) {
        this.q = q;
    }

    @StrutsParameter
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    @StrutsParameter
    public void setPage(int page) {
        this.page = page;
    }

    @StrutsParameter
    public void setSize(int size) {
        this.size = size;
    }
}
