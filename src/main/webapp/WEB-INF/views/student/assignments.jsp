<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="My Assignments" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="card">
    <div class="card-header">
        <ul class="nav nav-tabs card-header-tabs">
            <li class="nav-item">
                <a class="nav-link active" data-bs-toggle="tab" href="#pending">Pending</a>
            </li>
            <li class="nav-item">
                <a class="nav-link" data-bs-toggle="tab" href="#submitted">Submitted</a>
            </li>
            <li class="nav-item">
                <a class="nav-link" data-bs-toggle="tab" href="#graded">Graded</a>
            </li>
        </ul>
    </div>
    <div class="card-body">
        <div class="tab-content">
            <div class="tab-pane fade show active" id="pending">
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
                            <c:forEach items="${pendingAssignments}" var="assignment">
                                <tr>
                                    <td>${assignment.title}</td>
                                    <td>${assignment.classRoom.name}</td>
                                    <td>
                                        <fmt:formatDate value="${assignment.deadline}" 
                                                      pattern="MMM dd, yyyy HH:mm"/>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${assignment.deadline.time < currentTime}">
                                                <span class="badge bg-danger">Overdue</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-warning">Pending</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <button class="btn btn-sm btn-primary" 
                                                onclick="submitAssignment(${assignment.id})">
                                            Submit
                                        </button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="tab-pane fade" id="submitted">
                <!-- Similar table structure for submitted assignments -->
                <div class="table-responsive">
                    <table class="table">
                        <thead>
                            <tr>
                                <th>Title</th>
                                <th>Class</th>
                                <th>Submitted Date</th>
                                <th>Status</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${submittedAssignments}" var="submission">
                                <tr>
                                    <td>${submission.assignment.title}</td>
                                    <td>${submission.assignment.classRoom.name}</td>
                                    <td>
                                        <fmt:formatDate value="${submission.submissionDate}" 
                                                      pattern="MMM dd, yyyy HH:mm"/>
                                    </td>
                                    <td>
                                        <span class="badge bg-info">Submitted</span>
                                    </td>
                                    <td>
                                        <button class="btn btn-sm btn-info" 
                                                onclick="viewSubmission(${submission.id})">
                                            View
                                        </button>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </div>

            <div class="tab-pane fade" id="graded">
                <!-- Similar table structure for graded assignments -->
                <div class="table-responsive">
                    <table class="table">
                        <thead>
                            <tr>
                                <th>Title</th>
                                <th>Class</th>
                                <th>Grade</th>
                                <th>Feedback</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${gradedAssignments}" var="submission">
                                <tr>
                                    <td>${submission.assignment.title}</td>
                                    <td>${submission.assignment.classRoom.name}</td>
                                    <td>${submission.marks}</td>
                                    <td>
                                        <button class="btn btn-sm btn-secondary" 
                                                onclick="viewFeedback('${submission.feedback}')">
                                            View Feedback
                                        </button>
                                    </td>
                                    <td>
                                        <button class="btn btn-sm btn-info" 
                                                onclick="viewSubmission(${submission.id})">
                                            View
                                        </button>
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
                        <label for="submissionFile" class="form-label">Upload File</label>
                        <input type="file" class="form-control" id="submissionFile" 
                               name="file" required>
                    </div>
                    <div class="mb-3">
                        <label for="comments" class="form-label">Comments (Optional)</label>
                        <textarea class="form-control" id="comments" name="comments" 
                                  rows="3"></textarea>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">
                        Close
                    </button>
                    <button type="submit" class="btn btn-primary">Submit</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
function submitAssignment(assignmentId) {
    document.getElementById('assignmentId').value = assignmentId;
    new bootstrap.Modal(document.getElementById('submitAssignmentModal')).show();
}

function viewSubmission(submissionId) {
    window.location.href = '${pageContext.request.contextPath}/submission/view?id=' + submissionId;
}

function viewFeedback(feedback) {
    alert(feedback); // In a real application, use a modal or better UI
}
</script>

<%@ include file="../common/layout/footer.jsp" %> 