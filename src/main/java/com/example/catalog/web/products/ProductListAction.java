package com.example.catalog.web.products;

import com.example.catalog.model.Category;
import com.example.catalog.model.Product;
import com.example.catalog.service.Page;
import com.example.catalog.service.ProductQuery;
import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.interceptor.parameter.StrutsParameter;

import java.util.List;

/**
 * {@code GET /products/list}: search, filter, sort and page through products. Configured in {@code struts.xml}
 * with a {@code dispatcher} result to {@code /WEB-INF/jsp/products/list.jsp}.
 *
 * <p>Since Struts 7, {@code struts.parameters.requireAnnotations} is on by default: a request parameter is
 * only bound if its setter carries {@link StrutsParameter}. Everything else (for example {@code results})
 * cannot be set from a request.
 */
public class ProductListAction extends CatalogActionSupport {

    private String q;
    private Long categoryId;
    private int page = 1;
    private int size = 10;
    private String sort = "name";
    private String dir = "asc";

    private Page<Product> results;
    private List<Category> categories;

    @Override
    public String execute() {
        categories = categoryService().findAll();
        results = productService().search(new ProductQuery(q, categoryId, page, size, sort, !"desc".equals(dir)));
        page = results.getNumber();
        return SUCCESS;
    }

    /** @param column a sortable column; @return the direction a click on its header should sort in */
    public String nextDir(String column) {
        return column.equals(sort) && "asc".equals(dir) ? "desc" : "asc";
    }

    public String getQ() {
        return q;
    }

    @StrutsParameter
    public void setQ(String q) {
        this.q = q;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    @StrutsParameter
    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public int getPage() {
        return page;
    }

    @StrutsParameter
    public void setPage(int page) {
        this.page = page;
    }

    public int getSize() {
        return size;
    }

    @StrutsParameter
    public void setSize(int size) {
        this.size = size;
    }

    public String getSort() {
        return sort;
    }

    @StrutsParameter
    public void setSort(String sort) {
        this.sort = ProductQuery.SORTABLE.contains(sort) ? sort : "name";
    }

    public String getDir() {
        return dir;
    }

    @StrutsParameter
    public void setDir(String dir) {
        this.dir = "desc".equals(dir) ? "desc" : "asc";
    }

    public Page<Product> getResults() {
        return results;
    }

    public List<Category> getCategories() {
        return categories;
    }
}
