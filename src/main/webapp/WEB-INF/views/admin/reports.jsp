<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Reports" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="row">
    <div class="col-md-3">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0"><spring:message code="reports.categories"/></h5>
            </div>
            <div class="list-group list-group-flush">
                <a href="#academic" class="list-group-item list-group-item-action active" data-bs-toggle="list">
                    <i class="bi bi-mortarboard"></i> <spring:message code="reports.academic"/>
                </a>
                <a href="#attendance" class="list-group-item list-group-item-action" data-bs-toggle="list">
                    <i class="bi bi-calendar-check"></i> <spring:message code="reports.attendance"/>
                </a>
                <a href="#performance" class="list-group-item list-group-item-action" data-bs-toggle="list">
                    <i class="bi bi-graph-up"></i> <spring:message code="reports.performance"/>
                </a>
                <a href="#system" class="list-group-item list-group-item-action" data-bs-toggle="list">
                    <i class="bi bi-gear"></i> <spring:message code="reports.system"/>
                </a>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h5 class="mb-0"><spring:message code="reports.export.options"/></h5>
            </div>
            <div class="card-body">
                <div class="mb-3">
                    <label class="form-label"><spring:message code="reports.format"/></label>
                    <select class="form-select" id="exportFormat">
                        <option value="pdf">PDF</option>
                        <option value="excel">Excel</option>
                        <option value="csv">CSV</option>
                    </select>
                </div>
                <button class="btn btn-primary w-100" onclick="generateReport()">
                    <i class="bi bi-download"></i> <spring:message code="reports.generate"/>
                </button>
            </div>
        </div>
    </div>

    <div class="col-md-9">
        <div class="tab-content">
            <!-- Academic Reports -->
            <div class="tab-pane fade show active" id="academic">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0"><spring:message code="reports.academic"/></h5>
                    </div>
                    <div class="card-body">
                        <form id="academicReportForm">
                            <div class="row mb-3">
                                <div class="col-md-4">
                                    <label class="form-label">
                                        <spring:message code="reports.academic.year"/>
                                    </label>
                                    <select class="form-select" name="academicYear">
                                        <c:forEach items="${academicYears}" var="year">
                                            <option value="${year}">${year}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">
                                        <spring:message code="reports.term"/>
                                    </label>
                                    <select class="form-select" name="term">
                                        <option value="all"><spring:message code="reports.all.terms"/></option>
                                        <option value="1">Term 1</option>
                                        <option value="2">Term 2</option>
                                        <option value="3">Term 3</option>
                                    </select>
                                </div>
                                <div class="col-md-4">
                                    <label class="form-label">
                                        <spring:message code="reports.class"/>
                                    </label>
                                    <select class="form-select" name="classId">
                                        <option value="all"><spring:message code="reports.all.classes"/></option>
                                        <c:forEach items="${classes}" var="class">
                                            <option value="${class.id}">${class.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label class="form-label">
                                    <spring:message code="reports.include"/>
                                </label>
                                <div class="form-check">
                                    <input type="checkbox" class="form-check-input" name="includeGrades" checked>
                                    <label class="form-check-label">
                                        <spring:message code="reports.grades"/>
                                    </label>
                                </div>
                                <div class="form-check">
                                    <input type="checkbox" class="form-check-input" name="includeAttendance" checked>
                                    <label class="form-check-label">
                                        <spring:message code="reports.attendance"/>
                                    </label>
                                </div>
                                <div class="form-check">
                                    <input type="checkbox" class="form-check-input" name="includeComments">
                                    <label class="form-check-label">
                                        <spring:message code="reports.teacher.comments"/>
                                    </label>
                                </div>
                            </div>
                        </form>

                        <div class="report-preview mt-4">
                            <h6><spring:message code="reports.preview"/></h6>
                            <div class="table-responsive">
                                <table class="table table-bordered">
                                    <thead>
                                        <tr>
                                            <th><spring:message code="reports.class"/></th>
                                            <th><spring:message code="reports.students"/></th>
                                            <th><spring:message code="reports.assignments"/></th>
                                            <th><spring:message code="reports.average.grade"/></th>
                                            <th><spring:message code="reports.completion.rate"/></th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach items="${reportPreview}" var="row">
                                            <tr>
                                                <td>${row.className}</td>
                                                <td>${row.studentCount}</td>
                                                <td>${row.assignmentCount}</td>
                                                <td>${row.averageGrade}%</td>
                                                <td>${row.completionRate}%</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- Other report tabs... -->
        </div>
    </div>
</div>

<script>
function generateReport() {
    const format = document.getElementById('exportFormat').value;
    const formData = new FormData(document.getElementById('academicReportForm'));
    
    window.location.href = `${pageContext.request.contextPath}/admin/reports/generate?` + 
                          `format=${format}&` + new URLSearchParams(formData).toString();
}

// Dynamic form updates
document.querySelectorAll('select, input[type="checkbox"]').forEach(element => {
    element.addEventListener('change', () => {
        updateReportPreview();
    });
});

function updateReportPreview() {
    const formData = new FormData(document.getElementById('academicReportForm'));
    
    fetch('${pageContext.request.contextPath}/admin/reports/preview', {
        method: 'POST',
        body: formData
    })
    .then(response => response.json())
    .then(data => {
        // Update preview table with new data
        const tbody = document.querySelector('.report-preview tbody');
        tbody.innerHTML = data.map(row => `
            <tr>
                <td>${row.className}</td>
                <td>${row.studentCount}</td>
                <td>${row.assignmentCount}</td>
                <td>${row.averageGrade}%</td>
                <td>${row.completionRate}%</td>
            </tr>
        `).join('');
    });
}
</script>

<%@ include file="../common/layout/footer.jsp" %> 