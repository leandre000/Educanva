package com.ams.service.impl;

import com.ams.dao.NotificationDAO;
import com.ams.model.*;
import com.ams.service.NotificationService;
import com.ams.util.HibernateUtil;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class NotificationServiceImpl implements NotificationService {

    private final NotificationDAO notificationDAO;

    @Autowired
    public NotificationServiceImpl(NotificationDAO notificationDAO) {
        this.notificationDAO = notificationDAO;
    }

    @Override
    public void notifyNewAssignment(Assignment assignment) {
        String message = String.format("New assignment '%s' has been created for %s",
                assignment.getTitle(), assignment.getClassRoom().getName());

        for (User student : assignment.getClassRoom().getStudents()) {
            createNotification(student, message, NotificationType.ASSIGNMENT_CREATED);
        }
    }
    @Override
    public void deleteNotification(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            Notification notification = session.get(Notification.class, id);
            if (notification != null) {
                session.delete(notification);
            }
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public void notifyAssignmentUpdate(Assignment assignment) {
        String message = String.format("Assignment '%s' has been updated",
                assignment.getTitle());

        for (User student : assignment.getClassRoom().getStudents()) {
            createNotification(student, message, NotificationType.ASSIGNMENT_UPDATED);
        }
    }

    @Override
    public void notifyAssignmentCancellation(Assignment assignment) {
        String message = String.format("Assignment '%s' has been cancelled",
                assignment.getTitle());

        for (User student : assignment.getClassRoom().getStudents()) {
            createNotification(student, message, NotificationType.ASSIGNMENT_CANCELLED);
        }
    }

    @Override
    public void notifyTeacherNewSubmission(Submission submission) {
        String message = String.format("New submission received for '%s' from %s %s",
                submission.getAssignment().getTitle(),
                submission.getStudent().getFirstName(),
                submission.getStudent().getLastName());

        createNotification(
            submission.getAssignment().getTeacher(),
            message,
            NotificationType.SUBMISSION_RECEIVED
        );
    }

    @Override
    public void notifyStudentGraded(Submission submission) {
        String message = String.format("Your submission for '%s' has been graded. Score: %.2f",
                submission.getAssignment().getTitle(),
                submission.getScore());

        createNotification(
            submission.getStudent(),
            message,
            NotificationType.MARKS_UPDATED
        );
    }

    @Override
    public void notifyCourseEnrollment(User user, Course course) {
        String message = String.format("You have been enrolled in the course: %s",
                course.getName());

        createNotification(user, message, NotificationType.COURSE_UPDATED);
    }

    @Override
    public void notifyClassEnrollment(User user, ClassRoom classRoom) {
        String message = String.format("You have been enrolled in the class: %s",
                classRoom.getName());

        createNotification(user, message, NotificationType.CLASS_UPDATED);
    }

    @Override
    public void notifyClarificationRequest(User student, Assignment assignment, String requestMessage) {
        String message = String.format("Clarification requested for '%s' by %s %s: %s",
                assignment.getTitle(),
                student.getFirstName(),
                student.getLastName(),
                requestMessage);

        createNotification(
            assignment.getTeacher(),
            message,
            NotificationType.CLARIFICATION_REQUEST
        );
    }

    @Override
    public List<Notification> getUserNotifications(User user) {
        return notificationDAO.findByUserId(user.getId());
    }

    @Override
    public List<Notification> getUnreadNotifications(User user) {
        return notificationDAO.findUnreadByUserId(user.getId());
    }

    @Override
    public void markAsRead(Notification notification) {
        notification.setReadAt(Timestamp.valueOf(LocalDateTime.now()));
        notificationDAO.save(notification);
    }

    @Override
    public void markAllAsRead(User user) {
        notificationDAO.markAllAsRead(user);
    }

    @Override
    public void sendWelcomeNotification(User user) {
        // Implementation for sending a welcome notification
        System.out.println("Welcome " + user.getUsername() + "!");
    }

    private void createNotification(User user, String message, NotificationType type) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setMessage(message);
        notification.setType(type);
        notification.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        notificationDAO.save(notification);
    }
}