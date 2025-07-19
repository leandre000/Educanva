package com.ams.dao.impl;

import com.ams.dao.SubmissionDAO;
import com.ams.model.Assignment;
import com.ams.model.Submission;
import com.ams.model.User;
import com.ams.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;

public class SubmissionDAOImpl extends GenericDAOImpl<Submission> implements SubmissionDAO {

    @Override
    public List<Submission> findByAssignment(Assignment assignment) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Submission WHERE assignment = :assignment ORDER BY submissionDate DESC",
                    Submission.class)
                    .setParameter("assignment", assignment)
                    .list();
        }
    }
    @Override
    public long countByAssignmentId(Long assignmentId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return (long) session.createQuery(
                            "SELECT COUNT(s) FROM Submission s WHERE s.assignment.id = :assignmentId")
                    .setParameter("assignmentId", assignmentId)
                    .uniqueResult();
        }
    }

    @Override
    public List<Submission> findByStudent(User student) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Submission WHERE student = :student ORDER BY submissionDate DESC",
                    Submission.class)
                    .setParameter("student", student)
                    .list();
        }
    }

    @Override
    public List<Submission> findByAssignmentAndStudent(Assignment assignment, User student) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Submission WHERE assignment = :assignment AND student = :student ORDER BY submissionDate DESC",
                    Submission.class)
                    .setParameter("assignment", assignment)
                    .setParameter("student", student)
                    .list();
        }
    }

    @Override
    public List<Submission> findPendingGrading(User teacher) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "FROM Submission s WHERE s.assignment.teacher = :teacher AND s.score IS NULL",
                    Submission.class)
                    .setParameter("teacher", teacher)
                    .list();
        }
    }
    @Override
    public Double getAverageScoreByAssignmentId(Long assignmentId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Assuming that the marks are stored in the 'marks' field of the Submission entity
            return (Double) session.createQuery(
                            "SELECT AVG(s.score) FROM Submission s WHERE s.assignment.id = :assignmentId")
                    .setParameter("assignmentId", assignmentId)
                    .uniqueResult();
        }
    }

} 