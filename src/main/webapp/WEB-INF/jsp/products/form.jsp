<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<s:set var="isNew" value="product.id == null"/>
<s:set var="pageTitle" value="#isNew ? getText('product.new') : getText('product.edit')"/>
<s:set var="activeNav" value="#isNew ? 'new' : 'products'"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>

<nav aria-label="breadcrumb">
    <ol class="breadcrumb">
        <li class="breadcrumb-item"><a href="<s:url action="list"/>"><s:text name="products.title"/></a></li>
        <s:if test="!#isNew">
            <li class="breadcrumb-item"><a href="<s:url action="view"><s:param name="id" value="product.id"/></s:url>"><s:property value="product.name"/></a></li>
        </s:if>
        <li class="breadcrumb-item active" aria-current="page"><s:property value="#pageTitle"/></li>
    </ol>
</nav>

<div class="row justify-content-center">
    <div class="col-lg-9">
        <div class="card shadow-sm">
            <div class="card-header bg-white">
                <h1 class="h4 mb-0 py-1"><s:property value="#pageTitle"/></h1>
            </div>
            <div class="card-body">
                <s:if test="hasFieldErrors()">
                    <div class="alert alert-danger py-2" role="alert" id="form-errors">
                        <i class="bi bi-exclamation-circle me-1"></i><s:text name="form.hasErrors"/>
                    </div>
                </s:if>

                <%-- multipart/form-data: the actionFileUpload interceptor hands the file to withUploadedFiles() --%>
                <s:form action="save" namespace="/products" method="post" enctype="multipart/form-data" id="productForm" novalidate="novalidate">
                    <%-- CSRF protection: synchronizer token checked by the token interceptor --%>
                    <s:token/>
                    <s:hidden name="product.id"/>
                    <s:hidden name="product.version"/>

                    <div class="row g-3">
                        <div class="col-md-4">
                            <label for="sku" class="form-label"><s:text name="product.sku"/> <span class="text-danger">*</span></label>
                            <s:textfield name="product.sku" id="sku" cssClass="form-control font-monospace" cssErrorClass="is-invalid"
                                         maxlength="8" placeholder="ABC-1234" aria-describedby="skuHelp"/>
                            <s:fielderror fieldName="product.sku" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                            <div id="skuHelp" class="form-text"><s:text name="product.sku.help"/></div>
                        </div>
                        <div class="col-md-8">
                            <label for="name" class="form-label"><s:text name="product.name"/> <span class="text-danger">*</span></label>
                            <s:textfield name="product.name" id="name" cssClass="form-control" cssErrorClass="is-invalid" maxlength="120"/>
                            <s:fielderror fieldName="product.name" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                        </div>

                        <div class="col-md-4">
                            <label for="categoryId" class="form-label"><s:text name="product.category"/> <span class="text-danger">*</span></label>
                            <s:select name="categoryId" id="categoryId" list="categories" listKey="id" listValue="name"
                                      headerKey="" headerValue="%{getText('form.choose')}" cssClass="form-select" cssErrorClass="is-invalid"/>
                            <s:fielderror fieldName="categoryId" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                        </div>
                        <div class="col-md-3">
                            <label for="price" class="form-label"><s:text name="product.price"/> <span class="text-danger">*</span></label>
                            <div class="input-group has-validation">
                                <span class="input-group-text">$</span>
                                <s:textfield name="product.price" id="price" type="text" inputmode="decimal" cssClass="form-control text-end" cssErrorClass="is-invalid"/>
                            </div>
                            <s:fielderror fieldName="product.price" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                        </div>
                        <div class="col-md-2">
                            <label for="quantity" class="form-label"><s:text name="product.quantity"/></label>
                            <s:textfield name="product.quantity" id="quantity" type="number" min="0" cssClass="form-control text-end" cssErrorClass="is-invalid"/>
                            <s:fielderror fieldName="product.quantity" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                        </div>
                        <div class="col-md-3">
                            <label for="releaseDate" class="form-label"><s:text name="product.releaseDate"/></label>
                            <%-- IsoLocalDateConverter renders and parses yyyy-MM-dd, what <input type="date"> uses --%>
                            <s:textfield name="product.releaseDate" id="releaseDate" type="date" cssClass="form-control" cssErrorClass="is-invalid"/>
                            <s:fielderror fieldName="product.releaseDate" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                        </div>

                        <div class="col-12">
                            <label for="description" class="form-label"><s:text name="product.description"/></label>
                            <s:textarea name="product.description" id="description" rows="4" cssClass="form-control" cssErrorClass="is-invalid"/>
                            <s:fielderror fieldName="product.description" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                        </div>

                        <div class="col-md-7">
                            <label for="image" class="form-label"><s:text name="product.image"/></label>
                            <s:file name="image" id="image" accept="image/png,image/jpeg,image/gif,image/webp" cssClass="form-control" cssErrorClass="is-invalid"/>
                            <s:fielderror fieldName="image" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                            <div class="form-text"><s:text name="product.image.help"/></div>
                            <s:if test="product.hasImage">
                                <div class="form-check mt-2">
                                    <s:checkbox name="removeImage" id="removeImage" cssClass="form-check-input"/>
                                    <label class="form-check-label" for="removeImage"><s:text name="product.image.remove"/></label>
                                </div>
                            </s:if>
                        </div>
                        <div class="col-md-5 d-flex align-items-center">
                            <s:if test="product.hasImage">
                                <img src="<s:url action="image"><s:param name="id" value="product.id"/><s:param name="v" value="product.version"/></s:url>"
                                     alt="" class="img-thumbnail product-thumb">
                            </s:if>
                        </div>

                        <div class="col-12">
                            <div class="form-check form-switch">
                                <s:checkbox name="product.active" id="active" cssClass="form-check-input" role="switch"/>
                                <label class="form-check-label" for="active"><s:text name="product.active.label"/></label>
                            </div>
                        </div>
                    </div>

                    <hr class="my-4">
                    <div class="d-flex justify-content-end gap-2">
                        <s:if test="#isNew">
                            <a class="btn btn-outline-secondary" href="<s:url action="list"/>"><s:text name="button.cancel"/></a>
                        </s:if>
                        <s:else>
                            <a class="btn btn-outline-secondary" href="<s:url action="view"><s:param name="id" value="product.id"/></s:url>"><s:text name="button.cancel"/></a>
                        </s:else>
                        <button type="submit" class="btn btn-primary" id="saveButton"><i class="bi bi-check-lg me-1"></i><s:text name="button.save"/></button>
                    </div>
                </s:form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
