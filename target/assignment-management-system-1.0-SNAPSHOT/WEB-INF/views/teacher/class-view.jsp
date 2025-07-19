<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Class Details" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="row">
    <div class="col-md-8">
        <div class="card mb-4">
            <div class="card-header">
                <div class="d-flex justify-content-between align-items-center">
                    <h5 class="mb-0">${classRoom.name}</h5>
                    <button class="btn btn-primary" data-bs-toggle="modal" 
                            data-bs-target="#createAssignmentModal">
                        Create Assignment
                    </button>
                </div>
            </div>
            <div class="card-body">
                <div class="mb-4">
                    <h6>Assignments</h6>
                    <div class="table-responsive">
                        <table class="table">
                            <thead>
                                <tr>
                                    <th>Title</th>
                                    <th>Due Date</th>
                                    <th>Submissions</th>
                                    <th>Average Grade</th>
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
                                        <td>${assignment.submissions.size()} / ${classRoom.students.size()}</td>
                                        <td>${assignmentAverages[assignment.id]}%</td>
                                        <td>
                                            <a href="${pageContext.request.contextPath}/assignment/submissions?id=${assignment.id}" 
                                               class="btn btn-sm btn-primary">View Submissions</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </div>

                <div class="mb-4">
                    <h6>Students</h6>
                    <div class="table-responsive">
                        <table class="table">
                            <thead>
                                <tr>
                                    <th>Name</th>
                                    <th>Email</th>
                                    <th>Assignments Completed</th>
                                    <th>Average Grade</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${students}" var="student">
                                    <tr>
                                        <td>${student.firstName} ${student.lastName}</td>
                                        <td>${student.email}</td>
                                        <td>${studentProgress[student.id].completed} / ${assignments.size()}</td>
                                        <td>${studentAverages[student.id]}%</td>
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
                <h5 class="mb-0">Class Statistics</h5>
            </div>
            <div class="card-body">
                <div class="mb-3">
                    <h6>Overall Performance</h6>
                    <div class="progress mb-2">
                        <div class="progress-bar" role="progressbar" 
                             style="width: ${classAverage}%">
                            ${classAverage}%
                        </div>
                    </div>
                    <small class="text-muted">Class Average Grade</small>
                </div>

                <div class="mb-3">
                    <h6>Assignment Completion</h6>
                    <div class="progress mb-2">
                        <div class="progress-bar bg-success" role="progressbar" 
                             style="width: ${completionRate}%">
                            ${completionRate}%
                        </div>
                    </div>
                    <small class="text-muted">Overall Completion Rate</small>
                </div>

                <div class="mb-3">
                    <h6>Quick Stats</h6>
                    <ul class="list-unstyled">
                        <li>Total Students: ${students.size()}</li>
                        <li>Total Assignments: ${assignments.size()}</li>
                        <li>Active Assignments: ${activeAssignments}</li>
                        <li>Pending Reviews: ${pendingReviews}</li>
                    </ul>
                </div>
            </div>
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
            <form action="${pageContext.request.contextPath}/assignment/create" method="post" 
                  enctype="multipart/form-data">
                <input type="hidden" name="classRoomId" value="${classRoom.id}">
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="title" class="form-label">Title</label>
                        <input type="text" class="form-control" id="title" name="title" required>
                    </div>
                    <div class="mb-3">
                        <label for="description" class="form-label">Description</label>
                        <textarea class="form-control" id="description" name="description" 
                                  rows="3" required></textarea>
                    </div>
                    <div class="mb-3">
                        <label for="deadline" class="form-label">Deadline</label>
                        <input type="datetime-local" class="form-control" id="deadline" 
                               name="deadline" required>
                    </div>
                    <div class="mb-3">
                        <label for="file" class="form-label">Attachment (Optional)</label>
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

<%@ include file="../common/layout/footer.jsp" %> 