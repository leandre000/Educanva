package com.ams.service;

public interface EmailService {
    void sendWelcomeEmail(String to, String username);
    void sendPasswordResetEmail(String to, String temporaryPassword);
    void sendAssignmentNotification(String to, String assignmentTitle);
    void sendGradeNotification(String to, String assignmentTitle, float grade);
    void sendCourseEnrollmentNotification(String to, String courseName);
    void sendClassEnrollmentNotification(String to, String className);
} 