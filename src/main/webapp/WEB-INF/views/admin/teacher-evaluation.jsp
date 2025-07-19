<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="spring" uri="http://www.springframework.org/tags" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Teacher Evaluation Report" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="card">
    <div class="card-header">
        <div class="d-flex justify-content-between align-items-center">
            <h5 class="mb-0"><spring:message code="teacher.evaluation.title"/></h5>
            <div>
                <button class="btn btn-primary" onclick="exportEvaluation()">
                    <i class="bi bi-download"></i> <spring:message code="button.export"/>
                </button>
            </div>
        </div>
    </div>
    <div class="card-body">
        <form id="evaluationForm" class="row g-3 mb-4">
            <div class="col-md-4">
                <label class="form-label"><spring:message code="teacher.name"/></label>
                <select class="form-select" name="teacherId" onchange="loadEvaluationData()">
                    <option value=""><spring:message code="select.teacher"/></option>
                    <c:forEach items="${teachers}" var="teacher">
                        <option value="${teacher.id}">${teacher.firstName} ${teacher.lastName}</option>
                    </c:forEach>
                </select>
            </div>
            <div class="col-md-4">
                <label class="form-label"><spring:message code="evaluation.period"/></label>
                <select class="form-select" name="period" onchange="loadEvaluationData()">
                    <option value="term">Term</option>
                    <option value="year">Year</option>
                    <option value="all">All Time</option>
                </select>
            </div>
        </form>

        <div id="evaluationData" class="mt-4">
            <div class="row">
                <div class="col-md-3">
                    <div class="card bg-light">
                        <div class="card-body">
                            <h6><spring:message code="classes.taught"/></h6>
                            <div class="display-4 mb-2" id="classCount">--</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <div class="card bg-light">
                        <div class="card-body">
                            <h6><spring:message code="total.students"/></h6>
                            <div class="display-4 mb-2" id="studentCount">--</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <div class="card bg-light">
                        <div class="card-body">
                            <h6><spring:message code="assignments.given"/></h6>
                            <div class="display-4 mb-2" id="assignmentCount">--</div>
                        </div>
                    </div>
                </div>
                <div class="col-md-3">
                    <div class="card bg-light">
                        <div class="card-body">
                            <h6><spring:message code="average.class.grade"/></h6>
                            <div class="display-4 mb-2" id="averageGrade">--</div>
                        </div>
                    </div>
                </div>
            </div>

            <div class="row mt-4">
                <div class="col-md-6">
                    <h6><spring:message code="class.performance"/></h6>
                    <canvas id="classPerformanceChart"></canvas>
                </div>
                <div class="col-md-6">
                    <h6><spring:message code="grading.timeline"/></h6>
                    <canvas id="gradingTimelineChart"></canvas>
                </div>
            </div>

            <div class="mt-4">
                <h6><spring:message code="class.breakdown"/></h6>
                <div class="table-responsive">
                    <table class="table table-striped">
                        <thead>
                            <tr>
                                <th><spring:message code="class.name"/></th>
                                <th><spring:message code="student.count"/></th>
                                <th><spring:message code="assignments"/></th>
                                <th><spring:message code="average.grade"/></th>
                                <th><spring:message code="completion.rate"/></th>
                            </tr>
                        </thead>
                        <tbody id="classBreakdown">
                            <!-- Dynamically populated -->
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="mt-4">
                <h6><spring:message code="student.feedback"/></h6>
                <div id="feedbackContainer">
                    <!-- Dynamically populated -->
                </div>
            </div>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
let classPerformanceChart = null;
let gradingTimelineChart = null;

function loadEvaluationData() {
    const formData = new FormData(document.getElementById('evaluationForm'));
    const params = new URLSearchParams(formData);
    
    fetch(`${pageContext.request.contextPath}/admin/evaluation/data?${params}`)
        .then(response => response.json())
        .then(data => updateEvaluationDisplay(data));
}

function updateEvaluationDisplay(data) {
    // Update statistics
    document.getElementById('classCount').textContent = data.classCount;
    document.getElementById('studentCount').textContent = data.studentCount;
    document.getElementById('assignmentCount').textContent = data.assignmentCount;
    document.getElementById('averageGrade').textContent = `${data.averageGrade}%`;
    
    // Update class performance chart
    if (classPerformanceChart) {
        classPerformanceChart.destroy();
    }
    
    const classCtx = document.getElementById('classPerformanceChart').getContext('2d');
    classPerformanceChart = new Chart(classCtx, {
        type: 'bar',
        data: {
            labels: data.classPerformance.labels,
            datasets: [{
                label: '<spring:message code="average.grade"/>',
                data: data.classPerformance.grades,
                backgroundColor: 'rgba(75, 192, 192, 0.2)',
                borderColor: 'rgb(75, 192, 192)',
                borderWidth: 1
            }]
        },
        options: {
            scales: {
                y: {
                    beginAtZero: true,
                    max: 100
                }
            }
        }
    });
    
    // Update grading timeline chart
    if (gradingTimelineChart) {
        gradingTimelineChart.destroy();
    }
    
    const timelineCtx = document.getElementById('gradingTimelineChart').getContext('2d');
    gradingTimelineChart = new Chart(timelineCtx, {
        type: 'line',
        data: {
            labels: data.gradingTimeline.labels,
            datasets: [{
                label: '<spring:message code="grading.time"/>',
                data: data.gradingTimeline.times,
                borderColor: 'rgb(75, 192, 192)',
                tension: 0.1
            }]
        }
    });
    
    // Update class breakdown
    const breakdownHtml = data.classes.map(cls => `
        <tr>
            <td>${cls.name}</td>
            <td>${cls.studentCount}</td>
            <td>${cls.assignmentCount}</td>
            <td>${cls.averageGrade}%</td>
            <td>${cls.completionRate}%</td>
        </tr>
    `).join('');
    document.getElementById('classBreakdown').innerHTML = breakdownHtml;
    
    // Update student feedback
    const feedbackHtml = data.feedback.map(fb => `
        <div class="card mb-2">
            <div class="card-body">
                <div class="d-flex justify-content-between">
                    <small class="text-muted">${fb.date}</small>
                    <div class="text-warning">
                        ${'★'.repeat(fb.rating)}${'☆'.repeat(5-fb.rating)}
                    </div>
                </div>
                <p class="mb-0">${fb.comment}</p>
            </div>
        </div>
    `).join('');
    document.getElementById('feedbackContainer').innerHTML = feedbackHtml;
}

function exportEvaluation() {
    const formData = new FormData(document.getElementById('evaluationForm'));
    const params = new URLSearchParams(formData);
    window.location.href = `${pageContext.request.contextPath}/admin/evaluation/export?${params}`;
}
</script>

<%@ include file="../common/layout/footer.jsp" %> 