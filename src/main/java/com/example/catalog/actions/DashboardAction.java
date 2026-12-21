package com.example.catalog.actions;

import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.convention.annotation.Namespace;

import java.math.BigDecimal;

/**
 * {@code GET /dashboard}, mapped by convention: no {@code @Action} and no XML. The class name gives the action
 * name {@code dashboard} and the {@code success} result {@code /WEB-INF/content/dashboard.jsp}.
 * {@link Namespace} puts it in {@code /} rather than the default namespace {@code ""}, because the XML package
 * for {@code /} has a default action (the redirect to the product list) that would otherwise answer first.
 *
 * <p>The page shows a few figures rendered on the server, and loads the per-category table and the live
 * search from the JSON endpoints under {@code /api} with {@code fetch()}.
 */
@Namespace("/")
public class DashboardAction extends CatalogActionSupport {

    /** Products with fewer units than this count as low stock. */
    public static final int LOW_STOCK = 10;

    private long productCount;
    private long lowStockCount;
    private BigDecimal stockValue;

    @Override
    public String execute() {
        productCount = productService().count();
        lowStockCount = productService().countLowStock(LOW_STOCK);
        stockValue = productService().totalStockValue();
        return SUCCESS;
    }

    public long getProductCount() {
        return productCount;
    }

    public long getLowStockCount() {
        return lowStockCount;
    }

    public BigDecimal getStockValue() {
        return stockValue;
    }

    public int getLowStockThreshold() {
        return LOW_STOCK;
    }
}
