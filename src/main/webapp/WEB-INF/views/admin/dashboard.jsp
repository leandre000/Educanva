<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="title" value="Admin Dashboard" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="row mb-4">
    <div class="col-md-4">
        <div class="card bg-primary text-white">
            <div class="card-body">
                <h5 class="card-title">Total Students</h5>
                <h2 class="card-text">${totalStudents}</h2>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card bg-success text-white">
            <div class="card-body">
                <h5 class="card-title">Total Teachers</h5>
                <h2 class="card-text">${totalTeachers}</h2>
            </div>
        </div>
    </div>
    <div class="col-md-4">
        <div class="card bg-info text-white">
            <div class="card-body">
                <h5 class="card-title">Total Classes</h5>
                <h2 class="card-text">${classRooms.size()}</h2>
            </div>
        </div>
    </div>
</div>

<div class="row">
    <div class="col-md-6">
        <div class="card">
            <div class="card-header">
                <h5 class="card-title mb-0">Recent Classes</h5>
            </div>
            <div class="card-body">
                <div class="list-group">
                    <c:forEach items="${classRooms}" var="classRoom" end="4">
                        <a href="${pageContext.request.contextPath}/classroom/view?id=${classRoom.id}" 
                           class="list-group-item list-group-item-action">
                            <div class="d-flex w-100 justify-content-between">
                                <h6 class="mb-1">${classRoom.name}</h6>
                                <small>${classRoom.academicYear}</small>
                            </div>
                            <small>Students: ${classRoom.students.size()}</small>
                        </a>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>
    
    <div class="col-md-6">
        <div class="card">
            <div class="card-header">
                <h5 class="card-title mb-0">Class Performance</h5>
            </div>
            <div class="card-body">
                <div class="table-responsive">
                    <table class="table">
                        <thead>
                            <tr>
                                <th>Class</th>
                                <th>Average Grade</th>
                                <th>Assignments</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${classRooms}" var="classRoom" end="4">
                                <tr>
                                    <td>${classRoom.name}</td>
                                    <td>${avgGrade_classRoom.id}%</td>
                                    <td>${assignmentCount_classRoom.id}</td>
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