<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>

<c:set var="title" value="System Settings" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="row">
    <div class="col-md-3">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0"><spring:message code="settings.categories"/></h5>
            </div>
            <div class="list-group list-group-flush">
                <a href="#general" class="list-group-item list-group-item-action active" data-bs-toggle="list">
                    <i class="bi bi-gear"></i> <spring:message code="settings.general"/>
                </a>
                <a href="#localization" class="list-group-item list-group-item-action" data-bs-toggle="list">
                    <i class="bi bi-globe"></i> <spring:message code="settings.localization"/>
                </a>
                <a href="#email" class="list-group-item list-group-item-action" data-bs-toggle="list">
                    <i class="bi bi-envelope"></i> <spring:message code="settings.email"/>
                </a>
                <a href="#security" class="list-group-item list-group-item-action" data-bs-toggle="list">
                    <i class="bi bi-shield"></i> <spring:message code="settings.security"/>
                </a>
                <a href="#backup" class="list-group-item list-group-item-action" data-bs-toggle="list">
                    <i class="bi bi-cloud-upload"></i> <spring:message code="settings.backup"/>
                </a>
            </div>
        </div>
    </div>

    <div class="col-md-9">
        <div class="tab-content">
            <!-- General Settings -->
            <div class="tab-pane fade show active" id="general">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0"><spring:message code="settings.general"/></h5>
                    </div>
                    <div class="card-body">
                        <form action="${pageContext.request.contextPath}/admin/settings/general" method="post">
                            <div class="mb-3">
                                <label class="form-label">
                                    <spring:message code="settings.system.name"/>
                                </label>
                                <input type="text" class="form-control" name="systemName" 
                                       value="${settings.systemName}" required>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">
                                    <spring:message code="settings.academic.year"/>
                                </label>
                                <input type="text" class="form-control" name="academicYear" 
                                       value="${settings.academicYear}" required>
                            </div>
                            <button type="submit" class="btn btn-primary">
                                <spring:message code="button.save.changes"/>
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Localization Settings -->
            <div class="tab-pane fade" id="localization">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0"><spring:message code="settings.localization"/></h5>
                    </div>
                    <div class="card-body">
                        <form action="${pageContext.request.contextPath}/admin/settings/localization" method="post">
                            <div class="mb-3">
                                <label class="form-label">
                                    <spring:message code="settings.default.language"/>
                                </label>
                                <select class="form-select" name="defaultLanguage">
                                    <option value="en" ${settings.defaultLanguage == 'en' ? 'selected' : ''}>English</option>
                                    <option value="fr" ${settings.defaultLanguage == 'fr' ? 'selected' : ''}>Français</option>
                                    <option value="sw" ${settings.defaultLanguage == 'sw' ? 'selected' : ''}>Kiswahili</option>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">
                                    <spring:message code="settings.timezone"/>
                                </label>
                                <select class="form-select" name="timezone">
                                    <c:forEach items="${timezones}" var="tz">
                                        <option value="${tz}" ${settings.timezone == tz ? 'selected' : ''}>
                                            ${tz}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <div class="mb-3">
                                <label class="form-label">
                                    <spring:message code="settings.date.format"/>
                                </label>
                                <select class="form-select" name="dateFormat">
                                    <option value="MM/dd/yyyy" ${settings.dateFormat == 'MM/dd/yyyy' ? 'selected' : ''}>
                                        MM/DD/YYYY
                                    </option>
                                    <option value="dd/MM/yyyy" ${settings.dateFormat == 'dd/MM/yyyy' ? 'selected' : ''}>
                                        DD/MM/YYYY
                                    </option>
                                    <option value="yyyy-MM-dd" ${settings.dateFormat == 'yyyy-MM-dd' ? 'selected' : ''}>
                                        YYYY-MM-DD
                                    </option>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-primary">
                                <spring:message code="button.save.changes"/>
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- Other settings tabs... -->
        </div>
    </div>
</div>

<%@ include file="../common/layout/footer.jsp" %> 