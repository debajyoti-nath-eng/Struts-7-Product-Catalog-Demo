<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="pageTitle" value="product.name"/>
<s:set var="activeNav" value="'products'"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>

<nav aria-label="breadcrumb">
    <ol class="breadcrumb">
        <li class="breadcrumb-item"><a href="<s:url action="list"/>"><s:text name="products.title"/></a></li>
        <li class="breadcrumb-item active" aria-current="page"><s:property value="product.name"/></li>
    </ol>
</nav>

<div class="card shadow-sm" id="productDetails">
    <div class="row g-0">
        <div class="col-md-4 border-end d-flex align-items-center justify-content-center bg-light product-image-pane">
            <s:if test="product.hasImage">
                <img src="<s:url action="image"><s:param name="id" value="product.id"/><s:param name="v" value="product.version"/></s:url>"
                     alt="<s:property value="product.name"/>" class="img-fluid p-3 product-image">
            </s:if>
            <s:else>
                <div class="text-center text-secondary py-5">
                    <i class="bi bi-image display-3"></i>
                    <div class="small"><s:text name="product.noImage"/></div>
                </div>
            </s:else>
        </div>
        <div class="col-md-8">
            <div class="card-body p-4">
                <div class="d-flex justify-content-between align-items-start gap-2">
                    <div>
                        <span class="badge text-bg-light border mb-2"><s:property value="product.category.name"/></span>
                        <h1 class="h3 mb-1"><s:property value="product.name"/></h1>
                        <code class="fs-6"><s:property value="product.sku"/></code>
                    </div>
                    <div class="fs-3 fw-semibold text-primary text-nowrap"><s:text name="format.price"><s:param value="product.price"/></s:text></div>
                </div>

                <p class="mt-3 mb-4"><s:property value="product.description"/></p>

                <dl class="row mb-4">
                    <dt class="col-sm-4"><s:text name="product.quantity"/></dt>
                    <dd class="col-sm-8">
                        <s:property value="product.quantity"/>
                        <s:if test="product.quantity < 10"><span class="badge text-bg-warning ms-1"><s:text name="product.lowStock"/></span></s:if>
                    </dd>
                    <dt class="col-sm-4"><s:text name="product.stockValue"/></dt>
                    <dd class="col-sm-8"><s:text name="format.price"><s:param value="product.stockValue"/></s:text></dd>
                    <dt class="col-sm-4"><s:text name="product.releaseDate"/></dt>
                    <dd class="col-sm-8"><s:date name="product.releaseDate"/></dd>
                    <dt class="col-sm-4"><s:text name="product.status"/></dt>
                    <dd class="col-sm-8">
                        <s:if test="product.active"><span class="badge text-bg-success"><s:text name="product.active"/></span></s:if>
                        <s:else><span class="badge text-bg-secondary"><s:text name="product.inactive"/></span></s:else>
                    </dd>
                    <dt class="col-sm-4"><s:text name="product.updatedAt"/></dt>
                    <dd class="col-sm-8"><s:date name="product.updatedAtLocal" format="yyyy-MM-dd HH:mm"/> <span class="text-secondary small">(v<s:property value="product.version"/>)</span></dd>
                </dl>

                <div class="d-flex gap-2">
                    <a class="btn btn-primary" href="<s:url action="edit"><s:param name="id" value="product.id"/></s:url>" id="editButton"><i class="bi bi-pencil me-1"></i><s:text name="button.edit"/></a>
                    <button type="button" class="btn btn-outline-danger" data-bs-toggle="modal" data-bs-target="#deleteModal"
                            data-delete-id="<s:property value="product.id"/>" data-delete-name="<s:property value="product.name"/>"><i class="bi bi-trash3 me-1"></i><s:text name="button.delete"/></button>
                    <a class="btn btn-link ms-auto" href="<s:url action="list"/>"><i class="bi bi-arrow-left me-1"></i><s:text name="button.back"/></a>
                </div>
            </div>
        </div>
    </div>
</div>

<s:set var="deleteAction" value="'delete'"/>
<s:set var="deleteNamespace" value="'/products'"/>
<%@ include file="/WEB-INF/jsp/common/delete-modal.jspf" %>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
