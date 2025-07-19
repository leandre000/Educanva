<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Class Details" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="row">
    <div class="col-md-8">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0">${classRoom.name}</h5>
            </div>
            <div class="card-body">
                <div class="row mb-4">
                    <div class="col-md-6">
                        <h6>Class Information</h6>
                        <table class="table">
                            <tr>
                                <th>Teacher:</th>
                                <td>${classRoom.teacher.firstName} ${classRoom.teacher.lastName}</td>
                            </tr>
                            <tr>
                                <th>Academic Year:</th>
                                <td>${classRoom.academicYear}</td>
                            </tr>
                            <tr>
                                <th>Total Students:</th>
                                <td>${classRoom.students.size()}</td>
                            </tr>
                        </table>
                    </div>
                    <div class="col-md-6">
                        <h6>Your Progress</h6>
                        <table class="table">
                            <tr>
                                <th>Assignments Completed:</th>
                                <td>${completedAssignments} / ${totalAssignments}</td>
                            </tr>
                            <tr>
                                <th>Class Average:</th>
                                <td>${classAverage}%</td>
                            </tr>
                            <tr>
                                <th>Your Average:</th>
                                <td>${studentAverage}%</td>
                            </tr>
                        </table>
                    </div>
                </div>

                <div class="mb-4">
                    <h6>Assignments</h6>
                    <div class="table-responsive">
                        <table class="table">
                            <thead>
                                <tr>
                                    <th>Title</th>
                                    <th>Due Date</th>
                                    <th>Status</th>
                                    <th>Grade</th>
                                    <th>Actions</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${assignments}" var="assignment">
                                    <tr>
                                        <td>${assignment.title}</td>
                                        <td>
                                            <fmt:formatDate value="${assignment.deadline}" 
                                                          pattern="MMM dd, yyyy HH:mm"/>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${assignment.submitted}">
                                                    <span class="badge bg-success">Submitted</span>
                                                </c:when>
                                                <c:when test="${assignment.deadline.time < currentTime}">
                                                    <span class="badge bg-danger">Overdue</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="badge bg-warning">Pending</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:if test="${assignment.graded}">
                                                ${assignment.grade}%
                                            </c:if>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${assignment.submitted}">
                                                    <a href="${pageContext.request.contextPath}/submission/view?id=${assignment.submissionId}" 
                                                       class="btn btn-sm btn-info">
                                                        View Submission
                                                    </a>
                                                </c:when>
                                                <c:otherwise>
                                                    <button class="btn btn-sm btn-primary" 
                                                            onclick="submitAssignment(${assignment.id})">
                                                        Submit
                                                    </button>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <div class="col-md-4">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0">Performance Analytics</h5>
            </div>
            <div class="card-body">
                <div class="mb-4">
                    <h6>Grade Distribution</h6>
                    <canvas id="gradeDistributionChart"></canvas>
                </div>

                <div class="mb-4">
                    <h6>Assignment Completion</h6>
                    <div class="progress mb-2">
                        <div class="progress-bar bg-success" role="progressbar" 
                             style="width: ${(completedAssignments / totalAssignments) * 100}%">
                            ${(completedAssignments / totalAssignments) * 100}%
                        </div>
                    </div>
                    <small class="text-muted">
                        ${completedAssignments} out of ${totalAssignments} assignments completed
                    </small>
                </div>

                <div class="mb-4">
                    <h6>Grade Trend</h6>
                    <canvas id="gradeTrendChart"></canvas>
                </div>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h5 class="mb-0">Class Announcements</h5>
            </div>
            <div class="card-body">
                <div class="list-group">
                    <c:forEach items="${announcements}" var="announcement">
                        <div class="list-group-item">
                            <div class="d-flex w-100 justify-content-between">
                                <h6 class="mb-1">${announcement.title}</h6>
                                <small>
                                    <fmt:formatDate value="${announcement.date}" 
                                                  pattern="MMM dd"/>
                                </small>
                            </div>
                            <p class="mb-1">${announcement.content}</p>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</div>

<!-- Submit Assignment Modal -->
<div class="modal fade" id="submitAssignmentModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">Submit Assignment</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form id="submitForm" action="${pageContext.request.contextPath}/assignment/submit" 
                  method="post" enctype="multipart/form-data">
                <input type="hidden" id="assignmentId" name="assignmentId">
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="file" class="form-label">Upload File</label>
                        <input type="file" class="form-control" id="file" name="file" required>
                    </div>
                    <div class="mb-3">
                        <label for="comments" class="form-label">Comments (Optional)</label>
                        <textarea class="form-control" id="comments" name="comments" rows="3"></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                    <button type="submit" class="btn btn-primary">Submit</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
<script>
function submitAssignment(assignmentId) {
    document.getElementById('assignmentId').value = assignmentId;
    new bootstrap.Modal(document.getElementById('submitAssignmentModal')).show();
}

// Initialize grade distribution chart
const gradeCtx = document.getElementById('gradeDistributionChart').getContext('2d');
new Chart(gradeCtx, {
    type: 'bar',
    data: {
        labels: ${gradeLabels},
        datasets: [{
            label: 'Grade Distribution',
            data: ${gradeData},
            backgroundColor: 'rgba(75, 192, 192, 0.2)',
            borderColor: 'rgb(75, 192, 192)',
            borderWidth: 1
        }]
    },
    options: {
        scales: {
            y: {
                beginAtZero: true
            }
        }
    }
});

// Initialize grade trend chart
const trendCtx = document.getElementById('gradeTrendChart').getContext('2d');
new Chart(trendCtx, {
    type: 'line',
    data: {
        labels: ${trendLabels},
        datasets: [{
            label: 'Your Grades',
            data: ${trendData},
            borderColor: 'rgb(75, 192, 192)',
            tension: 0.1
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
</script>

<%@ include file="../common/layout/footer.jsp" %> 