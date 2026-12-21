<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%-- Convention plugin result for CategoriesAction: /WEB-INF/content/categories.jsp --%>
<s:set var="pageTitle" value="getText('nav.categories')"/>
<s:set var="activeNav" value="'categories'"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>

<h1 class="h3 mb-3"><s:text name="nav.categories"/></h1>

<div class="row g-4">
    <div class="col-lg-8">
        <div class="card shadow-sm">
            <div class="table-responsive">
                <table class="table align-middle mb-0" id="categoryTable">
                    <thead class="table-light">
                    <tr>
                        <th scope="col"><s:text name="category.name"/></th>
                        <th scope="col"><s:text name="category.description"/></th>
                        <th scope="col" class="text-end"><s:text name="nav.products"/></th>
                        <th scope="col"><span class="visually-hidden"><s:text name="products.actions"/></span></th>
                    </tr>
                    </thead>
                    <tbody>
                    <s:iterator value="categories">
                        <tr>
                            <td class="fw-medium"><s:property value="name"/></td>
                            <td class="text-secondary"><s:property value="description"/></td>
                            <td class="text-end">
                                <a href="<s:url action="list" namespace="/products"><s:param name="categoryId" value="id"/></s:url>"
                                   class="badge rounded-pill text-bg-primary text-decoration-none"><s:property value="productCount(id)"/></a>
                            </td>
                            <td class="text-end">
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
    </div>

    <div class="col-lg-4">
        <div class="card shadow-sm">
            <div class="card-header bg-white"><h2 class="h5 mb-0 py-1"><s:text name="category.new"/></h2></div>
            <div class="card-body">
                <%-- Annotation-validated form (@Validations on CategoriesAction.save) --%>
                <s:form action="categories-save" namespace="/" method="post" id="categoryForm" novalidate="novalidate">
                    <s:token/>
                    <div class="mb-3">
                        <label for="categoryName" class="form-label"><s:text name="category.name"/> <span class="text-danger">*</span></label>
                        <s:textfield name="name" id="categoryName" cssClass="form-control" cssErrorClass="is-invalid" maxlength="60"/>
                        <s:fielderror fieldName="name" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                    </div>
                    <div class="mb-3">
                        <label for="categoryDescription" class="form-label"><s:text name="category.description"/></label>
                        <s:textarea name="description" id="categoryDescription" rows="3" cssClass="form-control" cssErrorClass="is-invalid"/>
                        <s:fielderror fieldName="description" cssClass="invalid-feedback d-block list-unstyled mb-0"/>
                    </div>
                    <button type="submit" class="btn btn-primary w-100" id="addCategory"><i class="bi bi-plus-lg me-1"></i><s:text name="button.add"/></button>
                </s:form>
            </div>
        </div>
    </div>
</div>

<s:set var="deleteAction" value="'categories-delete'"/>
<s:set var="deleteNamespace" value="'/'"/>
<%@ include file="/WEB-INF/jsp/common/delete-modal.jspf" %>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
