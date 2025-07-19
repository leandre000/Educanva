<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Student Dashboard" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="row mb-4">
    <div class="col-md-4">
        <div class="card bg-primary text-white">
            <div class="card-body">
                <h5 class="card-title">My Classes</h5>
                <h2 class="card-text">${classRooms.size()}</h2>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card bg-warning text-white">
            <div class="card-body">
                <h5 class="card-title">Pending Assignments</h5>
                <h2 class="card-text">${pendingAssignments}</h2>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card bg-success text-white">
            <div class="card-body">
                <h5 class="card-title">Overall Average</h5>
                <h2 class="card-text">${overallAverage}%</h2>
            </div>
        </div>
    </div>
</div>

<div class="row">
    <div class="col-md-8">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0">Upcoming Assignments</h5>
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table">
                        <thead>
                            <tr>
                                <th>Title</th>
                                <th>Class</th>
                                <th>Due Date</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${upcomingAssignments}" var="assignment">
                                <tr>
                                    <td>${assignment.title}</td>
                                    <td>${assignment.classRoom.name}</td>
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
                                        <c:choose>
                                            <c:when test="${assignment.submitted}">
                                                <a href="${pageContext.request.contextPath}/submission/view?id=${assignment.submissionId}" 
                                                   class="btn btn-sm btn-info">View Submission</a>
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

        <div class="card">
            <div class="card-header">
                <h5 class="mb-0">Recent Grades</h5>
            </div>
            <div class="card-body">
                <div class="list-group">
                    <c:forEach items="${recentGrades}" var="submission">
                        <a href="${pageContext.request.contextPath}/submission/view?id=${submission.id}" 
                           class="list-group-item list-group-item-action">
                            <div class="d-flex w-100 justify-content-between">
                                <h6 class="mb-1">${submission.assignment.title}</h6>
                                <span class="badge bg-primary">${submission.marks}%</span>
                            </div>
                            <p class="mb-1">${submission.assignment.classRoom.name}</p>
                            <small>
                                Graded on: 
                                <fmt:formatDate value="${submission.gradedDate}" 
                                              pattern="MMM dd, yyyy"/>
                            </small>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>

    <div class="col-md-4">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0">My Classes</h5>
            </div>
            <div class="card-body">
                <div class="list-group">
                    <c:forEach items="${classRooms}" var="classRoom">
                        <a href="${pageContext.request.contextPath}/classroom/view?id=${classRoom.id}" 
                           class="list-group-item list-group-item-action">
                            <div class="d-flex w-100 justify-content-between">
                                <h6 class="mb-1">${classRoom.name}</h6>
                                <span class="badge bg-primary">${classAverages[classRoom.id]}%</span>
                            </div>
                            <p class="mb-1">
                                Completed: ${classProgress[classRoom.id].completed} / 
                                ${classProgress[classRoom.id].total} assignments
                            </p>
                            <div class="progress" style="height: 5px;">
                                <div class="progress-bar" role="progressbar" 
                                     style="width: ${(classProgress[classRoom.id].completed / 
                                                    classProgress[classRoom.id].total) * 100}%">
                                </div>
                            </div>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </div>

        <div class="card">
            <div class="card-header">
                <h5 class="mb-0">Performance Overview</h5>
            </div>
            <div class="card-body">
                <canvas id="performanceChart"></canvas>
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

// Initialize performance chart
const ctx = document.getElementById('performanceChart').getContext('2d');
new Chart(ctx, {
    type: 'line',
    data: {
        labels: ${performanceLabels},
        datasets: [{
            label: 'Assignment Grades',
            data: ${performanceData},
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
</script>

<%@ include file="../common/layout/footer.jsp" %> 