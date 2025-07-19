package com.ams.dao.impl;

import com.ams.dao.CourseDAO;
import com.ams.model.Course;
import com.ams.model.User;
import com.ams.util.HibernateUtil;
import org.hibernate.Session;
import java.util.List;
import java.util.Optional;

public class CourseDAOImpl extends GenericDAOImpl<Course> implements CourseDAO {

    @Override
    public Optional<Course> findById(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return Optional.ofNullable(session.get(Course.class, id));
        }
    }

    @Override
    public Optional<Course> findByCode(String code) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("FROM Course WHERE code = :code", Course.class)
                    .setParameter("code", code)
                    .uniqueResultOptional();
        }
    }

    @Override
    public List<Course> findByTeacher(User teacher) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT c FROM Course c JOIN c.users u WHERE u = :teacher AND u.role = 'TEACHER'",
                            Course.class)
                    .setParameter("teacher", teacher)
                    .list();
        }
    }

    @Override
    public List<Course> findByStudent(User student) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT c FROM Course c JOIN c.users u WHERE u = :student AND u.role = 'STUDENT'",
                            Course.class)
                    .setParameter("student", student)
                    .list();
        }
    }
}
