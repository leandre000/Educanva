package com.ams.service.impl;

import com.ams.service.EmailService;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;

public class EmailServiceImpl implements EmailService {
    private final String username = "pazzoamani@gmail.com";
    private final String password = "pass";
    private final Session session;

    public EmailServiceImpl() {
        Properties prop = new Properties();
        prop.put("mail.smtp.host", "smtp.gmail.com");
        prop.put("mail.smtp.port", "587");
        prop.put("mail.smtp.auth", "true");
        prop.put("mail.smtp.starttls.enable", "true");

        session = Session.getInstance(prop, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(username, password);
            }
        });
    }

    private void sendEmail(String to, String subject, String content) {
        try {
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(username));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(content);

            Transport.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void sendWelcomeEmail(String to, String username) {
        String subject = "Welcome to Assignment Management System";
        String content = String.format("Dear %s,\n\n"
                + "Welcome to the Assignment Management System! "
                + "Your account has been successfully created.\n\n"
                + "Best regards,\nAMS Team", username);
        sendEmail(to, subject, content);
    }

    @Override
    public void sendPasswordResetEmail(String to, String temporaryPassword) {
        String subject = "Password Reset - Assignment Management System";
        String content = String.format("Your temporary password is: %s\n\n"
                + "Please change your password after logging in.\n\n"
                + "Best regards,\nAMS Team", temporaryPassword);
        sendEmail(to, subject, content);
    }

    @Override
    public void sendAssignmentNotification(String to, String assignmentTitle) {
        String subject = "New Assignment Posted";
        String content = String.format("A new assignment '%s' has been posted.\n\n"
                + "Please log in to view the details.\n\n"
                + "Best regards,\nAMS Team", assignmentTitle);
        sendEmail(to, subject, content);
    }

    @Override
    public void sendGradeNotification(String to, String assignmentTitle, float grade) {
        String subject = "Assignment Graded";
        String content = String.format("Your assignment '%s' has been graded.\n"
                + "Grade: %.2f\n\n"
                + "Log in to view detailed feedback.\n\n"
                + "Best regards,\nAMS Team", assignmentTitle, grade);
        sendEmail(to, subject, content);
    }

    @Override
    public void sendCourseEnrollmentNotification(String to, String courseName) {
        String subject = "Course Enrollment Confirmation";
        String content = String.format("You have been enrolled in the course: %s\n\n"
                + "Best regards,\nAMS Team", courseName);
        sendEmail(to, subject, content);
    }

    @Override
    public void sendClassEnrollmentNotification(String to, String className) {
        String subject = "Class Enrollment Confirmation";
        String content = String.format("You have been enrolled in the class: %s\n\n"
                + "Best regards,\nAMS Team", className);
        sendEmail(to, subject, content);
    }
}
