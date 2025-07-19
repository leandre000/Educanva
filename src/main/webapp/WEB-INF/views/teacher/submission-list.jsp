<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Assignment Submissions" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="card">
    <div class="card-header">
        <div class="d-flex justify-content-between align-items-center">
            <h5 class="mb-0">Submissions for: ${assignment.title}</h5>
            <div>
                <button class="btn btn-secondary" onclick="downloadAllSubmissions(${assignment.id})">
                    <i class="bi bi-download"></i> Download All
                </button>
                <button class="btn btn-primary" onclick="exportGrades(${assignment.id})">
                    <i class="bi bi-file-earmark-spreadsheet"></i> Export Grades
                </button>
            </div>
        </div>
    </div>
    <div class="card-body">
        <div class="mb-3">
            <div class="row">
                <div class="col-md-4">
                    <div class="card bg-light">
                        <div class="card-body">
                            <h6 class="card-title">Submission Statistics</h6>
                            <p class="mb-1">Total Students: ${totalStudents}</p>
                            <p class="mb-1">Submitted: ${submissions.size()}</p>
                            <p class="mb-1">Graded: ${gradedCount}</p>
                            <p class="mb-0">Average Grade: ${averageGrade}</p>
                        </div>
                    </div>
                </div>
            </div>
        </div>

        <div class="table-responsive">
            <table class="table table-striped">
                <thead>
                    <tr>
                        <th>Student</th>
                        <th>Submission Date</th>
                        <th>Status</th>
                        <th>Grade</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${submissions}" var="submission">
                        <tr>
                            <td>${submission.student.firstName} ${submission.student.lastName}</td>
                            <td>
                                <fmt:formatDate value="${submission.submissionDate}" 
                                              pattern="MMM dd, yyyy HH:mm"/>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${not empty submission.marks}">
                                        <span class="badge bg-success">Graded</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-warning">Pending Review</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>${submission.marks}</td>
                            <td>
                                <button class="btn btn-sm btn-primary" 
                                        onclick="reviewSubmission(${submission.id})">
                                    Review
                                </button>
                                <a href="${pageContext.request.contextPath}${submission.filePath}" 
                                   class="btn btn-sm btn-info" download>
                                    <i class="bi bi-download"></i>
                                </a>
                            </td>
                        </tr>
                    </c:forEach>
                    
                    <!-- Show unsubmitted students -->
                    <c:forEach items="${unsubmittedStudents}" var="student">
                        <tr class="table-danger">
                            <td>${student.firstName} ${student.lastName}</td>
                            <td>-</td>
                            <td><span class="badge bg-danger">Not Submitted</span></td>
                            <td>-</td>
                            <td>-</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<script>
function reviewSubmission(submissionId) {
    window.location.href = '${pageContext.request.contextPath}/submission/review?id=' + submissionId;
}

function downloadAllSubmissions(assignmentId) {
    window.location.href = '${pageContext.request.contextPath}/assignment/download-all?id=' + assignmentId;
}

function exportGrades(assignmentId) {
    window.location.href = '${pageContext.request.contextPath}/assignment/export-grades?id=' + assignmentId;
}
</script>

<%@ include file="../common/layout/footer.jsp" %> 