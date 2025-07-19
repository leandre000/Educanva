<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Assignments" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="card">
    <div class="card-header">
        <div class="d-flex justify-content-between align-items-center">
            <h5 class="mb-0">Assignments</h5>
            <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#createAssignmentModal">
                Create Assignment
            </button>
        </div>
    </div>
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-striped">
                <thead>
                    <tr>
                        <th>Title</th>
                        <th>Class</th>
                        <th>Due Date</th>
                        <th>Submissions</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${assignments}" var="assignment">
                        <tr>
                            <td>${assignment.title}</td>
                            <td>${assignment.classRoom.name}</td>
                            <td>
                                <fmt:formatDate value="${assignment.deadline}" 
                                              pattern="MMM dd, yyyy HH:mm"/>
                            </td>
                            <td>${assignment.submissions.size()} / ${assignment.classRoom.students.size()}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${assignment.deadline.time < currentTime}">
                                        <span class="badge bg-danger">Closed</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="badge bg-success">Open</span>
                                    </c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <button class="btn btn-sm btn-info" 
                                        onclick="viewSubmissions(${assignment.id})">
                                    <i class="bi bi-file-earmark-text"></i>
                                </button>
                                <button class="btn btn-sm btn-primary" 
                                        onclick="editAssignment(${assignment.id})">
                                    <i class="bi bi-pencil"></i>
                                </button>
                                <button class="btn btn-sm btn-danger" 
                                        onclick="deleteAssignment(${assignment.id})">
                                    <i class="bi bi-trash"></i>
                                </button>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Create Assignment Modal -->
<div class="modal fade" id="createAssignmentModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">Create Assignment</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/assignment/create" 
                  method="post" enctype="multipart/form-data">
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="title" class="form-label">Title</label>
                        <input type="text" class="form-control" id="title" name="title" required>
                    </div>
                    <div class="mb-3">
                        <label for="description" class="form-label">Description</label>
                        <textarea class="form-control" id="description" name="description" rows="3" required></textarea>
                    </div>
                    <div class="mb-3">
                        <label for="classRoom" class="form-label">Class</label>
                        <select class="form-select" id="classRoom" name="classRoomId" required>
                            <option value="">Select Class</option>
                            <c:forEach items="${classRooms}" var="classRoom">
                                <option value="${classRoom.id}">${classRoom.name}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="deadline" class="form-label">Deadline</label>
                        <input type="datetime-local" class="form-control" id="deadline" name="deadline" required>
                    </div>
                    <div class="mb-3">
                        <label for="file" class="form-label">Attachment (optional)</label>
                        <input type="file" class="form-control" id="file" name="file">
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                    <button type="submit" class="btn btn-primary">Create Assignment</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
function viewSubmissions(assignmentId) {
    window.location.href = '${pageContext.request.contextPath}/assignment/submissions?id=' + assignmentId;
}

function editAssignment(assignmentId) {
    // Implement edit assignment functionality
}

function deleteAssignment(assignmentId) {
    if (confirm('Are you sure you want to delete this assignment?')) {
        window.location.href = '${pageContext.request.contextPath}/assignment/delete?id=' + assignmentId;
    }
}
</script>

<%@ include file="../common/layout/footer.jsp" %> 