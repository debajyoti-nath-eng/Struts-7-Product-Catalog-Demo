<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="getText('products.title')"/>
<s:set var="activeNav" value="'products'"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>

<div class="d-flex flex-wrap align-items-center justify-content-between gap-2 mb-3">
    <div>
        <h1 class="h3 mb-0"><s:text name="products.title"/></h1>
        <div class="text-secondary small" id="result-summary">
            <s:if test="results.totalElements > 0">
                <s:text name="products.summary">
                    <s:param value="results.firstElement"/><s:param value="results.lastElement"/><s:param value="results.totalElements"/>
                </s:text>
            </s:if>
        </div>
    </div>
    <a class="btn btn-primary" href="<s:url action="edit"/>"><i class="bi bi-plus-lg me-1"></i><s:text name="nav.newProduct"/></a>
</div>

<%-- Search form: a GET form so results can be bookmarked; the Struts tags re-fill the fields --%>
<s:form action="list" namespace="/products" method="get" cssClass="card card-body shadow-sm mb-3" id="searchForm">
    <div class="row g-2 align-items-end">
        <div class="col-md-5">
            <label for="q" class="form-label small text-secondary mb-1"><s:text name="search.text"/></label>
            <div class="input-group">
                <span class="input-group-text"><i class="bi bi-search"></i></span>
                <s:textfield name="q" id="q" cssClass="form-control" type="search" placeholder="%{getText('search.placeholder')}"/>
            </div>
        </div>
        <div class="col-md-3">
            <label for="categoryId" class="form-label small text-secondary mb-1"><s:text name="product.category"/></label>
            <s:select name="categoryId" id="categoryId" list="categories" listKey="id" listValue="name"
                      headerKey="" headerValue="%{getText('search.allCategories')}" cssClass="form-select"/>
        </div>
        <div class="col-md-2">
            <label for="size" class="form-label small text-secondary mb-1"><s:text name="search.pageSize"/></label>
            <s:select name="size" id="size" list="{5, 10, 20, 50}" cssClass="form-select"/>
        </div>
        <div class="col-md-2 d-flex gap-2">
            <s:hidden name="sort"/>
            <s:hidden name="dir"/>
            <button type="submit" class="btn btn-outline-primary flex-grow-1"><s:text name="button.search"/></button>
            <a class="btn btn-outline-secondary" href="<s:url action="list"/>" title="<s:text name="button.reset"/>"><i class="bi bi-x-lg"></i></a>
        </div>
    </div>
</s:form>

<s:if test="results.totalElements == 0">
    <div class="card card-body text-center text-secondary py-5 shadow-sm" id="no-results">
        <i class="bi bi-inbox display-6 mb-2"></i>
        <s:text name="products.none"/>
    </div>
</s:if>
<s:else>
    <div class="card shadow-sm">
        <div class="table-responsive">
            <table class="table table-hover align-middle mb-0" id="productTable">
                <thead class="table-light">
                <tr>
                    <s:iterator value="#{'sku':'product.sku', 'name':'product.name'}">
                        <th scope="col"><%@ include file="sort-link.jspf" %></th>
                    </s:iterator>
                    <th scope="col"><s:text name="product.category"/></th>
                    <s:iterator value="#{'price':'product.price', 'quantity':'product.quantity', 'releaseDate':'product.releaseDate'}">
                        <th scope="col" class="<s:if test="key != 'releaseDate'">text-end</s:if>"><%@ include file="sort-link.jspf" %></th>
                    </s:iterator>
                    <th scope="col"><s:text name="product.status"/></th>
                    <th scope="col" class="text-end"><span class="visually-hidden"><s:text name="products.actions"/></span></th>
                </tr>
                </thead>
                <tbody>
                <s:iterator value="results.content" var="p">
                    <tr>
                        <td><code><s:property value="sku"/></code></td>
                        <td>
                            <a href="<s:url action="view"><s:param name="id" value="id"/></s:url>" class="fw-medium text-decoration-none"><s:property value="name"/></a>
                            <s:if test="hasImage"><i class="bi bi-image text-secondary ms-1" title="<s:text name="product.image"/>"></i></s:if>
                        </td>
                        <td><span class="badge text-bg-light border"><s:property value="category.name"/></span></td>
                        <td class="text-end"><s:text name="format.price"><s:param value="price"/></s:text></td>
                        <td class="text-end">
                            <s:if test="quantity < 10"><span class="badge text-bg-warning" title="<s:text name="product.lowStock"/>"><s:property value="quantity"/></span></s:if>
                            <s:else><s:property value="quantity"/></s:else>
                        </td>
                        <td><s:date name="releaseDate"/></td>
                        <td>
                            <s:if test="active"><span class="badge text-bg-success"><s:text name="product.active"/></span></s:if>
                            <s:else><span class="badge text-bg-secondary"><s:text name="product.inactive"/></span></s:else>
                        </td>
                        <td class="text-end text-nowrap">
                            <a class="btn btn-sm btn-outline-secondary" href="<s:url action="edit"><s:param name="id" value="id"/></s:url>"
                               title="<s:text name="button.edit"/>"><i class="bi bi-pencil"></i></a>
                            <button type="button" class="btn btn-sm btn-outline-danger" data-bs-toggle="modal" data-bs-target="#deleteModal"
                                    data-delete-id="<s:property value="id"/>" data-delete-name="<s:property value="name"/>"
                                    title="<s:text name="button.delete"/>"><i class="bi bi-trash3"></i></button>
                        </td>
                    </tr>
                </s:iterator>
                </tbody>
            </table>
        </div>
    </div>

    <%-- Pagination --%>
    <s:if test="results.totalPages > 1">
        <nav class="mt-3" aria-label="<s:text name="pagination.label"/>">
            <ul class="pagination justify-content-center mb-0">
                <li class="page-item<s:if test="!results.hasPrevious"> disabled</s:if>">
                    <a class="page-link" href="<s:url action="list" includeParams="get"><s:param name="page" value="results.number - 1"/></s:url>"
                       aria-label="<s:text name="pagination.previous"/>">&laquo;</a>
                </li>
                <s:iterator value="results.pageNumbers" var="n">
                    <li class="page-item<s:if test="#n == results.number"> active</s:if>">
                        <a class="page-link" href="<s:url action="list" includeParams="get"><s:param name="page" value="#n"/></s:url>"><s:property value="#n"/></a>
                    </li>
                </s:iterator>
                <li class="page-item<s:if test="!results.hasNext"> disabled</s:if>">
                    <a class="page-link" href="<s:url action="list" includeParams="get"><s:param name="page" value="results.number + 1"/></s:url>"
                       aria-label="<s:text name="pagination.next"/>">&raquo;</a>
                </li>
            </ul>
        </nav>
    </s:if>
</s:else>

<s:set var="deleteAction" value="'delete'"/>
<s:set var="deleteNamespace" value="'/products'"/>
<%@ include file="/WEB-INF/jsp/common/delete-modal.jspf" %>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
