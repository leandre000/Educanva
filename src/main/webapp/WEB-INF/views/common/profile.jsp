<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="title" value="My Profile" scope="request"/>
<%@ include file="layout/header.jsp" %>

<div class="row justify-content-center">
    <div class="col-md-8">
        <div class="card">
            <div class="card-header">
                <ul class="nav nav-tabs card-header-tabs">
                    <li class="nav-item">
                        <a class="nav-link active" data-bs-toggle="tab" href="#profile">Profile</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" data-bs-toggle="tab" href="#security">Security</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link" data-bs-toggle="tab" href="#preferences">Preferences</a>
                    </li>
                </ul>
            </div>
            <div class="card-body">
                <div class="tab-content">
                    <!-- Profile Tab -->
                    <div class="tab-pane fade show active" id="profile">
                        <form action="${pageContext.request.contextPath}/user/update-profile" method="post">
                            <div class="row mb-3">
                                <div class="col-md-6">
                                    <label for="firstName" class="form-label">First Name</label>
                                    <input type="text" class="form-control" id="firstName" 
                                           name="firstName" value="${user.firstName}" required>
                                </div>
                                <div class="col-md-6">
                                    <label for="lastName" class="form-label">Last Name</label>
                                    <input type="text" class="form-control" id="lastName" 
                                           name="lastName" value="${user.lastName}" required>
                                </div>
                            </div>
                            <div class="mb-3">
                                <label for="email" class="form-label">Email</label>
                                <input type="email" class="form-control" id="email" 
                                       name="email" value="${user.email}" required>
                            </div>
                            <div class="mb-3">
                                <label for="phone" class="form-label">Phone Number</label>
                                <input type="tel" class="form-control" id="phone" 
                                       name="phone" value="${user.phone}">
                            </div>
                            <button type="submit" class="btn btn-primary">Update Profile</button>
                        </form>
                    </div>

                    <!-- Security Tab -->
                    <div class="tab-pane fade" id="security">
                        <form action="${pageContext.request.contextPath}/user/change-password" method="post">
                            <div class="mb-3">
                                <label for="currentPassword" class="form-label">Current Password</label>
                                <input type="password" class="form-control" id="currentPassword" 
                                       name="currentPassword" required>
                            </div>
                            <div class="mb-3">
                                <label for="newPassword" class="form-label">New Password</label>
                                <input type="password" class="form-control" id="newPassword" 
                                       name="newPassword" required>
                            </div>
                            <div class="mb-3">
                                <label for="confirmPassword" class="form-label">Confirm New Password</label>
                                <input type="password" class="form-control" id="confirmPassword" 
                                       name="confirmPassword" required>
                            </div>
                            <button type="submit" class="btn btn-primary">Change Password</button>
                        </form>

                        <hr>

                        <h6 class="mb-3">Two-Factor Authentication</h6>
                        <c:choose>
                            <c:when test="${user.twoFactorEnabled}">
                                <p class="text-success">
                                    <i class="bi bi-shield-check"></i> Two-factor authentication is enabled
                                </p>
                                <button class="btn btn-danger" onclick="disableTwoFactor()">
                                    Disable Two-Factor
                                </button>
                            </c:when>
                            <c:otherwise>
                                <p class="text-warning">
                                    <i class="bi bi-shield"></i> Two-factor authentication is not enabled
                                </p>
                                <button class="btn btn-success" onclick="enableTwoFactor()">
                                    Enable Two-Factor
                                </button>
                            </c:otherwise>
                        </c:choose>
                    </div>

                    <!-- Preferences Tab -->
                    <div class="tab-pane fade" id="preferences">
                        <form action="${pageContext.request.contextPath}/user/update-preferences" method="post">
                            <div class="mb-3">
                                <label class="form-label">Email Notifications</label>
                                <div class="form-check">
                                    <input type="checkbox" class="form-check-input" id="assignmentNotif" 
                                           name="notifications" value="assignments" 
                                           ${user.preferences.assignmentNotifications ? 'checked' : ''}>
                                    <label class="form-check-label" for="assignmentNotif">
                                        Assignment updates
                                    </label>
                                </div>
                                <div class="form-check">
                                    <input type="checkbox" class="form-check-input" id="gradeNotif" 
                                           name="notifications" value="grades" 
                                           ${user.preferences.gradeNotifications ? 'checked' : ''}>
                                    <label class="form-check-label" for="gradeNotif">
                                        Grade notifications
                                    </label>
                                </div>
                                <div class="form-check">
                                    <input type="checkbox" class="form-check-input" id="announcementNotif" 
                                           name="notifications" value="announcements" 
                                           ${user.preferences.announcementNotifications ? 'checked' : ''}>
                                    <label class="form-check-label" for="announcementNotif">
                                        Class announcements
                                    </label>
                                </div>
                            </div>
                            <div class="mb-3">
                                <label for="timezone" class="form-label">Timezone</label>
                                <select class="form-select" id="timezone" name="timezone">
                                    <c:forEach items="${timezones}" var="tz">
                                        <option value="${tz}" ${user.preferences.timezone == tz ? 'selected' : ''}>
                                            ${tz}
                                        </option>
                                    </c:forEach>
                                </select>
                            </div>
                            <button type="submit" class="btn btn-primary">Save Preferences</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>

<script>
function enableTwoFactor() {
    window.location.href = '${pageContext.request.contextPath}/user/enable-2fa';
}

function disableTwoFactor() {
    if (confirm('Are you sure you want to disable two-factor authentication?')) {
        window.location.href = '${pageContext.request.contextPath}/user/disable-2fa';
    }
}

// Password validation
document.querySelector('form[action*="change-password"]').addEventListener('submit', function(e) {
    const newPass = document.getElementById('newPassword').value;
    const confirmPass = document.getElementById('confirmPassword').value;
    
    if (newPass !== confirmPass) {
        e.preventDefault();
        alert('New passwords do not match!');
    }
});
</script>

<%@ include file="layout/footer.jsp" %> 