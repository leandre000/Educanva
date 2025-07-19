package com.ams.dao.impl;

import com.ams.dao.AssignmentDAO;
import com.ams.dao.impl.GenericDAOImpl;
import com.ams.model.Assignment;
import com.ams.model.ClassRoom;
import com.ams.model.Course;
import com.ams.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.query.Query;

import java.util.Date;
import java.util.List;

public class AssignmentDAOImpl extends GenericDAOImpl<Assignment> implements AssignmentDAO {

    @Override
    public List<Assignment> findByClassRoom(ClassRoom classRoom) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Query to get assignments by class room and order by due date
            return session.createQuery(
                            "FROM Assignment a WHERE a.classRoom = :classRoom ORDER BY a.dueDate",
                            Assignment.class)
                    .setParameter("classRoom", classRoom)
                    .list();
        }
    }
    @Override
    public List<Assignment> findByInstructorId(Long instructorId){
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Assignment a WHERE a.teacher.id = :instructorId";
            Query<Assignment> query = session.createQuery(hql, Assignment.class);
            query.setParameter("instructorId", instructorId);
            return query.list();
        }
    }
    @Override
    public List<Assignment> findByStudentId(Long studentId){
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Assignment a JOIN a.classRoom.students s WHERE s.id = :studentId";
            Query<Assignment> query = session.createQuery(hql, Assignment.class);
            query.setParameter("studentId", studentId);
            return query.list();
        }
    }
    @Override
    public List<Assignment> findByStatus(String status){
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql="FROM Assignment a WHERE a.status = :status";
            Query<Assignment> query = session.createQuery(hql, Assignment.class);
            query.setParameter("status", status);
            return query.list();
        }
    }

    @Override
    public List<Assignment> findByDueDateBefore(Date date) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Query to find assignments where the dueDate is before the given date
            String hql = "FROM Assignment a WHERE a.dueDate < :date";
            Query<Assignment> query = session.createQuery(hql, Assignment.class);
            query.setParameter("date", date);
            return query.list();
        }
    }
    @Override
    public List<Assignment> findByDueDateAfter(Date date) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Assignment a WHERE a.dueDate > :date";
            Query<Assignment> query = session.createQuery(hql, Assignment.class);
            query.setParameter("date", date);
            return query.list();
        }
    }
    @Override
    public List<Assignment> findByCourseId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Assignment a WHERE a.classRoom.course.id = :id";
            Query<Assignment> query = session.createQuery(hql, Assignment.class);
            query.setParameter("id", id);
            return query.list();
        }
    }


    @Override
    public Double getAverageScoreByClassRoomId(Long classRoomId) {
        // Hibernate query to calculate the average score of assignments for a specific class room
        String hql = "SELECT AVG(s.score) FROM Assignment a JOIN a.submissions s WHERE a.classRoom.id = :classRoomId";
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Double> query = session.createQuery(hql, Double.class);
            query.setParameter("classRoomId", classRoomId);

            // Execute the query and return the result
            return query.uniqueResult(); // Returns the average score or null if no results are found
        }
    }

    @Override
    public void deleteById(Long id) {
        // Find the assignment by ID
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Assignment assignment = session.get(Assignment.class, id);
            if (assignment != null) {
                // Delete the assignment
                session.beginTransaction();
                session.delete(assignment);
                session.getTransaction().commit();
            } else {
                // Handle the case where the assignment is not found
                System.out.println("Assignment with ID " + id + " not found.");
            }
        }
    }

    @Override
    public Long countSubmittedAssignmentsByClassRoomId(Long classRoomId) {
        // Query to count the number of assignments submitted for a particular class room
        // Assuming a submission is considered submitted if it has a score
        String hql = "SELECT COUNT(a) FROM Assignment a JOIN a.submissions s WHERE a.classRoom.id = :classRoomId AND s.score IS NOT NULL";
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query query = session.createQuery(hql);
            query.setParameter("classRoomId", classRoomId);
            return (Long) query.getSingleResult();
        }
    }

    @Override
    public List<Assignment> findPendingAssignments(ClassRoom classRoom) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            // Query to find assignments for the class room where the due date is in the future
            return session.createQuery(
                            "FROM Assignment a WHERE a.classRoom = :classRoom AND a.dueDate > CURRENT_TIMESTAMP",
                            Assignment.class)
                    .setParameter("classRoom", classRoom)
                    .list();
        }
    }

    @Override
    public List<Assignment> findByTitleContaining(String title) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Assignment a WHERE LOWER(a.title) LIKE LOWER(:title)";
            Query<Assignment> query = session.createQuery(hql, Assignment.class);
            query.setParameter("title", "%" + title + "%");
            return query.list();
        }
    }

    @Override
    public List<Assignment> findBySubmissionDateBetween(Date startDate, Date endDate) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Assignment a WHERE a.dueDate BETWEEN :startDate AND :endDate";
            Query<Assignment> query = session.createQuery(hql, Assignment.class);
            query.setParameter("startDate", startDate);
            query.setParameter("endDate", endDate);
            return query.list();
        }
    }

    @Override
    public Long countByCourseId(Long courseId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "FROM Assignment a WHERE a.classRoom.course.id = :courseId";
            Query<Long> query = session.createQuery(hql, Long.class);
            query.setParameter("courseId", courseId);
            return query.uniqueResult();
        }
    }

    @Override
    public Double getAverageScoreByCourseId(Long courseId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT AVG(s.score) FROM Assignment a " +
                        "JOIN a.submissions s " +
                        "WHERE a.classRoom.course.id = :courseId";
            Query<Double> query = session.createQuery(hql, Double.class);
            query.setParameter("courseId", courseId);
            return query.uniqueResult();
        }
    }
    @Override
    public List<Assignment> findByClassRoomTeacherId(Long teacherId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT a FROM Assignment a WHERE a.classRoom.teacher.id = :teacherId",
                            Assignment.class)
                    .setParameter("teacherId", teacherId)
                    .list();
        }
    }


    @Override
    public void saveAll(List<Assignment> assignments) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            for (Assignment assignment : assignments) {
                session.save(assignment);
            }
            session.getTransaction().commit();
        }
    }

    @Override
    public Long countSubmittedAssignmentsByCourseId(Long courseId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            String hql = "SELECT COUNT(DISTINCT a) FROM Assignment a " +
                        "JOIN a.submissions s " +
                        "WHERE a.classRoom.course.id = :courseId";
            Query<Long> query = session.createQuery(hql, Long.class);
            query.setParameter("courseId", courseId);
            return query.uniqueResult() != null ? query.uniqueResult() : 0L;
        }
    }
}
