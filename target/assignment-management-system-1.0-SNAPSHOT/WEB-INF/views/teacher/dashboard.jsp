<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Teacher Dashboard" scope="request"/>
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
        <div class="card bg-success text-white">
            <div class="card-body">
                <h5 class="card-title">Active Assignments</h5>
                <h2 class="card-text">${activeAssignments}</h2>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card bg-info text-white">
            <div class="card-body">
                <h5 class="card-title">Pending Reviews</h5>
                <h2 class="card-text">${pendingReviews}</h2>
            </div>
        </div>
    </div>
</div>

<div class="row">
    <div class="col-md-6">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0">Recent Submissions</h5>
            </div>
            <div class="card-body">
                <div class="list-group">
                    <c:forEach items="${recentSubmissions}" var="submission">
                        <a href="${pageContext.request.contextPath}/submission/review?id=${submission.id}" 
                           class="list-group-item list-group-item-action">
                            <div class="d-flex w-100 justify-content-between">
                                <h6 class="mb-1">${submission.assignment.title}</h6>
                                <small>
                                    <fmt:formatDate value="${submission.submissionDate}" 
                                                  pattern="MMM dd, HH:mm"/>
                                </small>
                            </div>
                            <p class="mb-1">${submission.student.firstName} ${submission.student.lastName}</p>
                            <small>${submission.assignment.classRoom.name}</small>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>

    <div class="col-md-6">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0">Upcoming Assignment Deadlines</h5>
            </div>
            <div class="card-body">
                <div class="list-group">
                    <c:forEach items="${upcomingDeadlines}" var="assignment">
                        <a href="${pageContext.request.contextPath}/assignment/submissions?id=${assignment.id}" 
                           class="list-group-item list-group-item-action">
                            <div class="d-flex w-100 justify-content-between">
                                <h6 class="mb-1">${assignment.title}</h6>
                                <small>
                                    <fmt:formatDate value="${assignment.deadline}" 
                                                  pattern="MMM dd, HH:mm"/>
                                </small>
                            </div>
                            <p class="mb-1">${assignment.classRoom.name}</p>
                            <small>
                                Submitted: ${assignment.submissions.size()} / 
                                ${assignment.classRoom.students.size()}
                            </small>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
</div>

<div class="row">
    <div class="col-12">
        <div class="card">
            <div class="card-header">
                <h5 class="mb-0">Class Performance Overview</h5>
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table">
                        <thead>
                            <tr>
                                <th>Class</th>
                                <th>Students</th>
                                <th>Assignments</th>
                                <th>Average Grade</th>
                                <th>Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${classRooms}" var="classRoom">
                                <tr>
                                    <td>${classRoom.name}</td>
                                    <td>${classRoom.students.size()}</td>
                                    <td>${classRoom.assignments.size()}</td>
                                    <td>${classAverages[classRoom.id]}%</td>
                                    <td>
                                        <a href="${pageContext.request.contextPath}/classroom/view?id=${classRoom.id}" 
                                           class="btn btn-sm btn-primary">View</a>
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

<%@ include file="../common/layout/footer.jsp" %> 