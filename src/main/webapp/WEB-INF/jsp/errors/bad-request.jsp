<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%-- Global result "bad-request": returned by the httpMethod interceptor (@HttpPost, @HttpGet) --%>
<% response.setStatus(405); %>
<s:set var="pageTitle" value="getText('error.method.title')"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="card shadow-sm text-center p-4" id="error-page" data-status="405">
            <i class="bi bi-sign-stop display-4 text-danger mb-2"></i>
            <h1 class="h3"><s:text name="error.method.title"/></h1>
            <p class="text-secondary mb-4"><s:text name="error.method.text"/></p>
            <div><a class="btn btn-primary" href="<s:url action="list" namespace="/products"/>"><i class="bi bi-arrow-left me-1"></i><s:text name="error.backToList"/></a></div>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
