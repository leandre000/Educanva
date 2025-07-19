package com.ams.service;

import com.ams.model.*;
import java.util.List;
import java.util.Optional;

public interface NotificationService {
    void notifyNewAssignment(Assignment assignment);
    void notifyAssignmentUpdate(Assignment assignment);
    void notifyAssignmentCancellation(Assignment assignment);
    void notifyTeacherNewSubmission(Submission submission);
    void notifyStudentGraded(Submission submission);
    void notifyCourseEnrollment(User user, Course course);
    void notifyClassEnrollment(User user, ClassRoom classRoom);
    void notifyClarificationRequest(User student, Assignment assignment, String message);
    List<Notification> getUserNotifications(User user);
    List<Notification> getUnreadNotifications(User user);
    void markAsRead(Notification notification);
    void markAllAsRead(User user);
    void deleteNotification(Long notificationId);
    void sendWelcomeNotification(User user);

} 