<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<c:set var="title" value="View Submission" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="card">
    <div class="card-header">
        <h5 class="mb-0">Assignment Submission Details</h5>
    </div>
    <div class="card-body">
        <div class="row">
            <div class="col-md-6">
                <h6>Assignment Information</h6>
                <table class="table">
                    <tr>
                        <th>Title:</th>
                        <td>${submission.assignment.title}</td>
                    </tr>
                    <tr>
                        <th>Class:</th>
                        <td>${submission.assignment.classRoom.name}</td>
                    </tr>
                    <tr>
                        <th>Due Date:</th>
                        <td>
                            <fmt:formatDate value="${submission.assignment.deadline}" 
                                          pattern="MMM dd, yyyy HH:mm"/>
                        </td>
                    </tr>
                    <tr>
                        <th>Description:</th>
                        <td>${submission.assignment.description}</td>
                    </tr>
                </table>
            </div>
            <div class="col-md-6">
                <h6>Submission Information</h6>
                <table class="table">
                    <tr>
                        <th>Submitted Date:</th>
                        <td>
                            <fmt:formatDate value="${submission.submissionDate}" 
                                          pattern="MMM dd, yyyy HH:mm"/>
                        </td>
                    </tr>
                    <tr>
                        <th>Status:</th>
                        <td>
                            <c:choose>
                                <c:when test="${not empty submission.marks}">
                                    <span class="badge bg-success">Graded</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-info">Submitted</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                    <c:if test="${not empty submission.marks}">
                        <tr>
                            <th>Grade:</th>
                            <td>${submission.marks}</td>
                        </tr>
                        <tr>
                            <th>Feedback:</th>
                            <td>${submission.feedback}</td>
                        </tr>
                    </c:if>
                </table>
            </div>
        </div>

        <div class="mt-4">
            <h6>Submitted File</h6>
            <c:if test="${not empty submission.filePath}">
                <a href="${pageContext.request.contextPath}${submission.filePath}" 
                   class="btn btn-primary" download>
                    <i class="bi bi-download"></i> Download Submission
                </a>
            </c:if>
        </div>

        <c:if test="${submission.assignment.deadline.time > currentTime && empty submission.marks}">
            <div class="mt-4">
                <h6>Update Submission</h6>
                <form action="${pageContext.request.contextPath}/submission/update" 
                      method="post" enctype="multipart/form-data">
                    <input type="hidden" name="submissionId" value="${submission.id}">
                    <div class="mb-3">
                        <label for="newFile" class="form-label">Upload New File</label>
                        <input type="file" class="form-control" id="newFile" name="file" required>
                    </div>
                    <button type="submit" class="btn btn-warning">Update Submission</button>
                </form>
            </div>
        </c:if>
    </div>
</div>

<%@ include file="../common/layout/footer.jsp" %> 