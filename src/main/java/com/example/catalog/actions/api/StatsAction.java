package com.example.catalog.actions.api;

import com.example.catalog.service.CategoryStat;
import com.example.catalog.web.CatalogActionSupport;
import org.apache.struts2.convention.annotation.Action;
import org.apache.struts2.convention.annotation.Result;
import org.apache.struts2.interceptor.httpmethod.HttpGet;

import java.util.List;

/** {@code GET /api/stats}: products, units and stock value per category as a JSON array. */
public class StatsAction extends CatalogActionSupport {

    private List<CategoryStat> stats;

    @Override
    @HttpGet
    @Action(value = "stats", results = @Result(type = "json", params = {"root", "stats", "noCache", "true"}))
    public String execute() {
        stats = productService().statsByCategory();
        return SUCCESS;
    }

    public List<CategoryStat> getStats() {
        return stats;
    }
}
