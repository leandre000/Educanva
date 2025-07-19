<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="title" value="Manage Classes" scope="request"/>
<%@ include file="../common/layout/header.jsp" %>

<div class="card">
    <div class="card-header">
        <div class="d-flex justify-content-between align-items-center">
            <h5 class="mb-0">Class Management</h5>
            <button type="button" class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#addClassModal">
                Create New Class
            </button>
        </div>
    </div>
    <div class="card-body">
        <div class="table-responsive">
            <table class="table table-striped">
                <thead>
                    <tr>
                        <th>Class Name</th>
                        <th>Academic Year</th>
                        <th>Teacher</th>
                        <th>Students</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${classRooms}" var="classRoom">
                        <tr>
                            <td>${classRoom.name}</td>
                            <td>${classRoom.academicYear}</td>
                            <td>
                                <select class="form-select form-select-sm" 
                                        onchange="assignTeacher(${classRoom.id}, this.value)">
                                    <option value="">Select Teacher</option>
                                    <c:forEach items="${teachers}" var="teacher">
                                        <option value="${teacher.id}" 
                                            ${classRoom.teacher.id == teacher.id ? 'selected' : ''}>
                                            ${teacher.firstName} ${teacher.lastName}
                                        </option>
                                    </c:forEach>
                                </select>
                            </td>
                            <td>${classRoom.students.size()} students</td>
                            <td>
                                <button class="btn btn-sm btn-info" onclick="viewStudents(${classRoom.id})">
                                    <i class="bi bi-people"></i>
                                </button>
                                <button class="btn btn-sm btn-primary" onclick="editClass(${classRoom.id})">
                                    <i class="bi bi-pencil"></i>
                                </button>
                                <button class="btn btn-sm btn-danger" onclick="deleteClass(${classRoom.id})">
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

<!-- Add Class Modal -->
<div class="modal fade" id="addClassModal" tabindex="-1">
    <div class="modal-dialog">
        <div class="modal-content">
            <div class="modal-header">
                <h5 class="modal-title">Create New Class</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <form action="${pageContext.request.contextPath}/classroom/create" method="post">
                <div class="modal-body">
                    <div class="mb-3">
                        <label for="className" class="form-label">Class Name</label>
                        <input type="text" class="form-control" id="className" name="name" required>
                    </div>
                    <div class="mb-3">
                        <label for="academicYear" class="form-label">Academic Year</label>
                        <input type="text" class="form-control" id="academicYear" name="academicYear" required>
                    </div>
                    <div class="mb-3">
                        <label for="teacherId" class="form-label">Teacher</label>
                        <select class="form-select" id="teacherId" name="teacherId">
                            <option value="">Select Teacher</option>
                            <c:forEach items="${teachers}" var="teacher">
                                <option value="${teacher.id}">
                                    ${teacher.firstName} ${teacher.lastName}
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Close</button>
                    <button type="submit" class="btn btn-primary">Create Class</button>
                </div>
            </form>
        </div>
    </div>
</div>

<script>
function assignTeacher(classId, teacherId) {
    if (teacherId) {
        fetch('${pageContext.request.contextPath}/classroom/assign-teacher', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/x-www-form-urlencoded',
            },
            body: `classId=${classId}&teacherId=${teacherId}`
        }).then(response => {
            if (response.ok) {
                location.reload();
            }
        });
    }
}

function viewStudents(classId) {
    window.location.href = '${pageContext.request.contextPath}/classroom/students?id=' + classId;
}

function editClass(classId) {
    // Implement edit class functionality
}

function deleteClass(classId) {
    if (confirm('Are you sure you want to delete this class?')) {
        window.location.href = '${pageContext.request.contextPath}/classroom/delete?id=' + classId;
    }
}
</script>

<%@ include file="../common/layout/footer.jsp" %> 