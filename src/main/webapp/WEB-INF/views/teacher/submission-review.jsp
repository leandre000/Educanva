<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="Review Submission" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="row">
    <div class="col-md-8">
        <div class="card mb-4">
            <div class="card-header">
                <h5 class="mb-0">Assignment Submission</h5>
            </div>
            <div class="card-body">
                <div class="row mb-4">
                    <div class="col-md-6">
                        <h6>Student Information</h6>
                        <table class="table">
                            <tr>
                                <th>Name:</th>
                                <td>${submission.student.firstName} ${submission.student.lastName}</td>
                            </tr>
                            <tr>
                                <th>Email:</th>
                                <td>${submission.student.email}</td>
                            </tr>
                            <tr>
                                <th>Submission Date:</th>
                                <td>
                                    <fmt:formatDate value="${submission.submissionDate}" 
                                                  pattern="MMM dd, yyyy HH:mm"/>
                                </td>
                            </tr>
                        </table>
                    </div>
                    <div class="col-md-6">
                        <h6>Assignment Information</h6>
                        <table class="table">
                            <tr>
                                <th>Title:</th>
                                <td>${submission.assignment.title}</td>
                            </tr>
                            <tr>
                                <th>Due Date:</th>
                                <td>
                                    <fmt:formatDate value="${submission.assignment.deadline}" 
                                                  pattern="MMM dd, yyyy HH:mm"/>
                                </td>
                            </tr>
                            <tr>
                                <th>Status:</th>
                                <td>
                                    <c:choose>
                                        <c:when test="${submission.submissionDate.time > submission.assignment.deadline.time}">
                                            <span class="badge bg-warning">Late Submission</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-success">On Time</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </table>
                    </div>
                </div>

                <div class="mb-4">
                    <h6>Submitted File</h6>
                    <a href="${pageContext.request.contextPath}${submission.filePath}" 
                       class="btn btn-primary" download>
                        <i class="bi bi-download"></i> Download Submission
                    </a>
                </div>

                <div class="mb-4">
                    <h6>Previous Submissions</h6>
                    <c:if test="${not empty previousSubmissions}">
                        <div class="table-responsive">
                            <table class="table table-sm">
                                <thead>
                                    <tr>
                                        <th>Date</th>
                                        <th>File</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach items="${previousSubmissions}" var="prev">
                                        <tr>
                                            <td>
                                                <fmt:formatDate value="${prev.submissionDate}" 
                                                              pattern="MMM dd, yyyy HH:mm"/>
                                            </td>
                                            <td>
                                                <a href="${pageContext.request.contextPath}${prev.filePath}" 
                                                   download>Download</a>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:if>
                    <c:if test="${empty previousSubmissions}">
                        <p class="text-muted">No previous submissions</p>
                    </c:if>
                </div>
            </div>
        </div>
    </div>

    <div class="col-md-4">
        <div class="card">
            <div class="card-header">
                <h5 class="mb-0">Grade Submission</h5>
            </div>
            <div class="card-body">
                <form action="${pageContext.request.contextPath}/submission/grade" method="post">
                    <input type="hidden" name="submissionId" value="${submission.id}">
                    
                    <div class="mb-3">
                        <label for="marks" class="form-label">Grade</label>
                        <input type="number" class="form-control" id="marks" name="marks" 
                               min="0" max="100" step="0.1" required 
                               value="${submission.marks}">
                    </div>

                    <div class="mb-3">
                        <label for="feedback" class="form-label">Feedback</label>
                        <textarea class="form-control" id="feedback" name="feedback" 
                                  rows="5" required>${submission.feedback}</textarea>
                    </div>

                    <div class="d-grid gap-2">
                        <button type="submit" class="btn btn-primary">Save Grade</button>
                        <a href="${pageContext.request.contextPath}/assignment/submissions?id=${submission.assignment.id}" 
                           class="btn btn-secondary">Back to Submissions</a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="../common/layout/footer.jsp" %> 