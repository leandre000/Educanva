package com.ams.dao.impl;

import com.ams.dao.ClassRoomDAO;
import com.ams.model.Assignment;
import com.ams.model.ClassRoom;
import com.ams.model.User;
import com.ams.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.List;
import java.util.Optional;

@Repository
public class ClassRoomDAOImpl implements ClassRoomDAO {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public ClassRoom save(ClassRoom classRoom) {
        getCurrentSession().saveOrUpdate(classRoom);
        return classRoom;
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
    public List<ClassRoom> findByTeacher(User teacher) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM ClassRoom c WHERE c.teacher = :teacher", ClassRoom.class)
                    .setParameter("teacher", teacher)
                    .list();
        }
    }
    @Override
    public List<ClassRoom> findByStudent(User student) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                            "SELECT c FROM ClassRoom c JOIN c.students s WHERE s = :student", ClassRoom.class)
                    .setParameter("student", student)
                    .list();
        }
    }



    @Override
    public void update(ClassRoom classRoom) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.update(classRoom);  // Update the entity
            session.getTransaction().commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    @Override
    public Optional<ClassRoom> findById(Long id) {
        ClassRoom classRoom = getCurrentSession().get(ClassRoom.class, id);
        return Optional.ofNullable(classRoom);
    }

    @Override
    public List<ClassRoom> findAll() {
        CriteriaBuilder cb = getCurrentSession().getCriteriaBuilder();
        CriteriaQuery<ClassRoom> cq = cb.createQuery(ClassRoom.class);
        Root<ClassRoom> root = cq.from(ClassRoom.class);
        cq.select(root);
        return getCurrentSession().createQuery(cq).getResultList();
    }

    @Override
    public void delete(ClassRoom classRoom) {
        getCurrentSession().delete(classRoom);
    }

    @Override
    public void deleteById(Long id) {
        ClassRoom classRoom = getCurrentSession().get(ClassRoom.class, id);
        if (classRoom != null) {
            getCurrentSession().delete(classRoom);
        }
    }

    @Override
    public List<ClassRoom> findByTeacherId(Long teacherId) {
        Query<ClassRoom> query = getCurrentSession().createQuery(
            "FROM ClassRoom c WHERE c.teacher.id = :teacherId", ClassRoom.class);
        query.setParameter("teacherId", teacherId);
        return query.getResultList();
    }

    @Override
    public List<ClassRoom> findByStudentId(Long studentId) {
        Query<ClassRoom> query = getCurrentSession().createQuery(
            "SELECT c FROM ClassRoom c JOIN c.students s WHERE s.id = :studentId", ClassRoom.class);
        query.setParameter("studentId", studentId);
        return query.getResultList();
    }

    @Override
    public List<ClassRoom> findByName(String name) {
        Query<ClassRoom> query = getCurrentSession().createQuery(
            "FROM ClassRoom c WHERE c.name = :name", ClassRoom.class);
        query.setParameter("name", name);
        return query.getResultList();
    }

    @Override
    public List<ClassRoom> findByNameContaining(String keyword) {
        Query<ClassRoom> query = getCurrentSession().createQuery(
            "FROM ClassRoom c WHERE LOWER(c.name) LIKE LOWER(:keyword)", ClassRoom.class);
        query.setParameter("keyword", "%" + keyword + "%");
        return query.getResultList();
    }

    @Override
    public List<ClassRoom> findBySubject(String subject) {
        Query<ClassRoom> query = getCurrentSession().createQuery(
            "FROM ClassRoom c WHERE c.subject = :subject", ClassRoom.class);
        query.setParameter("subject", subject);
        return query.getResultList();
    }

    @Override
    public List<ClassRoom> findActiveClassRooms() {
        return getCurrentSession().createQuery(
            "FROM ClassRoom c WHERE c.status = 'ACTIVE'", ClassRoom.class)
            .getResultList();
    }

    @Override
    public List<ClassRoom> findByAcademicYear(String academicYear) {
        Query<ClassRoom> query = getCurrentSession().createQuery(
            "FROM ClassRoom c WHERE c.academicYear = :academicYear", ClassRoom.class);
        query.setParameter("academicYear", academicYear);
        return query.getResultList();
    }

    @Override
    public long countByTeacherId(Long teacherId) {
        Query<Long> query = getCurrentSession().createQuery(
            "SELECT COUNT(c) FROM ClassRoom c WHERE c.teacher.id = :teacherId", Long.class);
        query.setParameter("teacherId", teacherId);
        return query.uniqueResult();
    }

    @Override
    public boolean existsByNameAndAcademicYear(String name, String academicYear) {
        Query<Long> query = getCurrentSession().createQuery(
            "SELECT COUNT(c) FROM ClassRoom c WHERE c.name = :name AND c.academicYear = :academicYear", 
            Long.class);
        query.setParameter("name", name);
        query.setParameter("academicYear", academicYear);
        return query.uniqueResult() > 0;
    }

    @Override
    public List<ClassRoom> findByTeacherIdAndStatus(Long teacherId, String status) {
        Query<ClassRoom> query = getCurrentSession().createQuery(
            "FROM ClassRoom c WHERE c.teacher.id = :teacherId AND c.status = :status", 
            ClassRoom.class);
        query.setParameter("teacherId", teacherId);
        query.setParameter("status", status);
        return query.getResultList();
    }
} 