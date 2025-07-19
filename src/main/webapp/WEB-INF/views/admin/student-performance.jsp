<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Student Performance Report" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="card">
    <div class="card-header">
        <div class="d-flex justify-content-between align-items-center">
            <h5 class="mb-0"><spring:message code="student.performance.title"/></h5>
            <div>
                <button class="btn btn-primary" onclick="exportReport()">
                    <i class="bi bi-download"></i> <spring:message code="button.export"/>
                </button>
            </div>
        </div>
    </div>
    <div class="card-body">
        <form id="filterForm" class="row g-3 mb-4">
            <div class="col-md-3">
                <label class="form-label"><spring:message code="student.class"/></label>
                <select class="form-select" name="classId" onchange="updateStudentList()">
                    <option value=""><spring:message code="select.class"/></option>
                    <c:forEach items="${classes}" var="class">
                        <option value="${class.id}">${class.name}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label"><spring:message code="student.name"/></label>
                <select class="form-select" name="studentId" onchange="loadPerformanceData()">
                    <option value=""><spring:message code="select.student"/></option>
                </select>
            </div>
            <div class="col-md-3">
                <label class="form-label"><spring:message code="academic.term"/></label>
                <select class="form-select" name="term" onchange="loadPerformanceData()">
                    <option value="all"><spring:message code="all.terms"/></option>
                    <option value="1">Term 1</option>
                    <option value="2">Term 2</option>
                    <option value="3">Term 3</option>
                </select>
            </div>
        </form>

        <div id="performanceData" class="mt-4">
            <div class="row">
                <div class="col-md-4">
                    <div class="card bg-light">
                        <div class="card-body">
                            <h6 class="card-title"><spring:message code="overall.performance"/></h6>
                            <div class="display-4 mb-2" id="overallGrade">--</div>
                            <div class="progress mb-2">
                                <div class="progress-bar" role="progressbar" style="width: 0%"></div>
                            </div>
                            <small class="text-muted" id="gradeStatus"></small>
                        </div>
                    </div>
                </div>
                <div class="col-md-8">
                    <canvas id="performanceChart"></canvas>
                </div>
            </div>

            <div class="mt-4">
                <h6><spring:message code="subject.breakdown"/></h6>
                <div class="table-responsive">
                    <table class="table table-striped">
                        <thead>
                            <tr>
                                <th><spring:message code="subject"/></th>
                                <th><spring:message code="assignments.completed"/></th>
                                <th><spring:message code="average.grade"/></th>
                                <th><spring:message code="trend"/></th>
                            </tr>
                        </thead>
                        <tbody id="subjectBreakdown">
                            <!-- Dynamically populated -->
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="mt-4">
                <h6><spring:message code="recent.assignments"/></h6>
                <div class="table-responsive">
                    <table class="table">
                        <thead>
                            <tr>
                                <th><spring:message code="assignment"/></th>
                                <th><spring:message code="subject"/></th>
                                <th><spring:message code="submission.date"/></th>
                                <th><spring:message code="grade"/></th>
                                <th><spring:message code="comments"/></th>
                            </tr>
                        </thead>
                        <tbody id="recentAssignments">
                            <!-- Dynamically populated -->
                        </tbody>
                    </table>
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
let performanceChart = null;

function updateStudentList() {
    const classId = document.querySelector('select[name="classId"]').value;
    fetch(`${pageContext.request.contextPath}/admin/students/class/${classId}`)
        .then(response => response.json())
        .then(students => {
            const select = document.querySelector('select[name="studentId"]');
            select.innerHTML = `<option value=""><spring:message code="select.student"/></option>`;
            students.forEach(student => {
                select.innerHTML += `<option value="${student.id}">${student.firstName} ${student.lastName}</option>`;
            });
        });
}

function loadPerformanceData() {
    const formData = new FormData(document.getElementById('filterForm'));
    const params = new URLSearchParams(formData);
    
    fetch(`${pageContext.request.contextPath}/admin/performance/data?${params}`)
        .then(response => response.json())
        .then(data => updatePerformanceDisplay(data));
}

function updatePerformanceDisplay(data) {
    // Update overall grade
    document.getElementById('overallGrade').textContent = `${data.overallGrade}%`;
    document.querySelector('.progress-bar').style.width = `${data.overallGrade}%`;
    
    // Update performance chart
    if (performanceChart) {
        performanceChart.destroy();
    }
    
    const ctx = document.getElementById('performanceChart').getContext('2d');
    performanceChart = new Chart(ctx, {
        type: 'line',
        data: {
            labels: data.timeline.labels,
            datasets: [{
                label: '<spring:message code="grade.progression"/>',
                data: data.timeline.grades,
                borderColor: 'rgb(75, 192, 192)',
                tension: 0.1
            }]
        },
        options: {
            responsive: true,
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100
                }
            }
        }
    });
    
    // Update subject breakdown
    const breakdownHtml = data.subjects.map(subject => `
        <tr>
            <td>${subject.name}</td>
            <td>${subject.completed}/${subject.total}</td>
            <td>${subject.average}%</td>
            <td>
                <span class="text-${subject.trend > 0 ? 'success' : 'danger'}">
                    ${subject.trend > 0 ? '↑' : '↓'} ${Math.abs(subject.trend)}%
                </span>
            </td>
        </tr>
    `).join('');
    document.getElementById('subjectBreakdown').innerHTML = breakdownHtml;
    
    // Update recent assignments
    const assignmentsHtml = data.recentAssignments.map(assignment => `
        <tr>
            <td>${assignment.title}</td>
            <td>${assignment.subject}</td>
            <td>${assignment.submissionDate}</td>
            <td>${assignment.grade}%</td>
            <td>${assignment.comments}</td>
        </tr>
    `).join('');
    document.getElementById('recentAssignments').innerHTML = assignmentsHtml;
}

function exportReport() {
    const formData = new FormData(document.getElementById('filterForm'));
    const params = new URLSearchParams(formData);
    window.location.href = `${pageContext.request.contextPath}/admin/performance/export?${params}`;
}
</script>

<%@ include file="../common/layout/footer.jsp" %> 