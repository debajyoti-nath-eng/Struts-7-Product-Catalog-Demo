<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="s" uri="/struts-tags" %>
<%-- Global result "notFound": NotFoundException mapped in struts.xml --%>
<% response.setStatus(404); %>
<s:set var="pageTitle" value="getText('error.notFound.title')"/>
<%@ include file="/WEB-INF/jsp/common/header.jspf" %>
<div class="row justify-content-center">
    <div class="col-lg-7">
        <div class="card shadow-sm text-center p-4" id="error-page" data-status="404">
            <i class="bi bi-search display-4 text-secondary mb-2"></i>
            <h1 class="h3"><s:text name="error.notFound.title"/></h1>
            <p class="text-secondary mb-4"><s:text name="error.notFound.text"/></p>
            <s:if test="exception != null"><p class="small"><code><s:property value="exception.message"/></code></p></s:if>
            <div><a class="btn btn-primary" href="<s:url action="list" namespace="/products"/>"><i class="bi bi-arrow-left me-1"></i><s:text name="error.backToList"/></a></div>
        </div>
    </div>
</div>
<%@ include file="/WEB-INF/jsp/common/footer.jspf" %>
