<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%-- Convention plugin result for DashboardAction. The table and the live search use the JSON API via fetch(). --%>
<s:set var="pageTitle" value="getText('dashboard.title')"/>
<s:set var="activeNav" value="'dashboard'"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>

<h1 class="h3 mb-3"><s:text name="dashboard.title"/></h1>

<div class="row g-3 mb-4">
    <div class="col-md-4">
        <div class="card shadow-sm h-100"><div class="card-body">
            <div class="text-secondary small text-uppercase"><s:text name="dashboard.products"/></div>
            <div class="display-6 fw-semibold" id="stat-products"><s:property value="productCount"/></div>
        </div></div>
    </div>
    <div class="col-md-4">
        <div class="card shadow-sm h-100"><div class="card-body">
            <div class="text-secondary small text-uppercase"><s:text name="dashboard.stockValue"/></div>
            <div class="display-6 fw-semibold" id="stat-value"><s:text name="format.price"><s:param value="stockValue"/></s:text></div>
        </div></div>
    </div>
    <div class="col-md-4">
        <div class="card shadow-sm h-100"><div class="card-body">
            <div class="text-secondary small text-uppercase"><s:text name="dashboard.lowStock"><s:param value="lowStockThreshold"/></s:text></div>
            <div class="display-6 fw-semibold text-warning-emphasis" id="stat-low"><s:property value="lowStockCount"/></div>
        </div></div>
    </div>
</div>

<div class="row g-4">
    <div class="col-lg-7">
        <div class="card shadow-sm h-100">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h2 class="h5 mb-0 py-1"><s:text name="dashboard.byCategory"/></h2>
                <code class="small">GET /api/stats</code>
            </div>
            <div class="card-body">
                <table class="table table-sm align-middle mb-0" id="statsTable"
                       data-stats-url="<s:url action="stats" namespace="/api"/>"
                       data-list-url="<s:url action="list" namespace="/products"/>">
                    <thead>
                    <tr>
                        <th scope="col"><s:text name="product.category"/></th>
                        <th scope="col" class="text-end"><s:text name="nav.products"/></th>
                        <th scope="col" class="text-end"><s:text name="dashboard.units"/></th>
                        <th scope="col" class="w-50"><s:text name="dashboard.stockValue"/></th>
                    </tr>
                    </thead>
                    <tbody><tr><td colspan="4" class="text-secondary"><s:text name="dashboard.loading"/></td></tr></tbody>
                </table>
            </div>
        </div>
    </div>
    <div class="col-lg-5">
        <div class="card shadow-sm h-100">
            <div class="card-header bg-white d-flex justify-content-between align-items-center">
                <h2 class="h5 mb-0 py-1"><s:text name="dashboard.quickSearch"/></h2>
                <code class="small">GET /api/products?q=</code>
            </div>
            <div class="card-body">
                <input type="search" class="form-control mb-3" id="quickSearch" autocomplete="off"
                       placeholder="<s:text name="search.placeholder"/>"
                       data-api-url="<s:url action="products" namespace="/api"/>"
                       data-view-url="<s:url action="view" namespace="/products"/>"
                       data-none-text="<s:text name="products.none"/>">
                <div class="list-group" id="quickResults"></div>
            </div>
        </div>
    </div>
</div>

<script src="${pageContext.request.contextPath}/assets/js/dashboard.js"></script>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
