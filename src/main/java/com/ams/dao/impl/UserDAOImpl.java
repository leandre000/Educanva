package com.ams.dao.impl;

import com.ams.dao.UserDAO;
import com.ams.model.User;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class UserDAOImpl implements UserDAO {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public User save(User user) {
        getCurrentSession().saveOrUpdate(user);
        return user;
    }

    // Updated findById to use Long instead of Integer
    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        User user = getCurrentSession().get(User.class, id);
        return Optional.ofNullable(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        CriteriaBuilder cb = getCurrentSession().getCriteriaBuilder();
        CriteriaQuery<User> cq = cb.createQuery(User.class);
        Root<User> root = cq.from(User.class);
        cq.select(root);
        return getCurrentSession().createQuery(cq).getResultList();
    }

    @Override
    public void delete(User user) {
        getCurrentSession().delete(user);
    }
    // Updated deleteById to use Long instead of Integer
    @Override
    public void deleteById(Long id) {
        User user = getCurrentSession().get(User.class, id);
        if (user != null) {
            getCurrentSession().delete(user);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        Query<User> query = getCurrentSession().createQuery(
                "FROM User u WHERE u.username = :username", User.class);
        query.setParameter("username", username);
        return Optional.ofNullable(query.uniqueResult());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        Query<User> query = getCurrentSession().createQuery(
                "FROM User u WHERE u.email = :email", User.class);
        query.setParameter("email", email);
        return Optional.ofNullable(query.uniqueResult());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        Query<Long> query = getCurrentSession().createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.username = :username", Long.class);
        query.setParameter("username", username);
        return query.uniqueResult() > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        Query<Long> query = getCurrentSession().createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.email = :email", Long.class);
        query.setParameter("email", email);
        return query.uniqueResult() > 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByRole(String role) {
        Query<User> query = getCurrentSession().createQuery(
                "FROM User u WHERE u.role = :role", User.class);
        query.setParameter("role", role);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByRoleAndStatus(String role, String status) {
        Query<User> query = getCurrentSession().createQuery(
                "FROM User u WHERE u.role = :role AND u.status = :status", User.class);
        query.setParameter("role", role);
        query.setParameter("status", status);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByDepartment(String department) {
        Query<User> query = getCurrentSession().createQuery(
                "FROM User u WHERE u.department = :department", User.class);
        query.setParameter("department", department);
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByNameContaining(String name) {
        Query<User> query = getCurrentSession().createQuery(
                "FROM User u WHERE LOWER(u.firstName) LIKE LOWER(:name) OR LOWER(u.lastName) LIKE LOWER(:name)",
                User.class);
        query.setParameter("name", "%" + name + "%");
        return query.getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findActiveUsers() {
        return getCurrentSession().createQuery(
                        "FROM User u WHERE u.status = 'ACTIVE'", User.class)
                .getResultList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findInactiveUsers() {
        return getCurrentSession().createQuery(
                        "FROM User u WHERE u.status = 'INACTIVE'", User.class)
                .getResultList();
    }

    @Override
    public void saveAll(List<User> users) {
        for (User user : users) {
            getCurrentSession().saveOrUpdate(user);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public long countByRole(String role) {
        Query<Long> query = getCurrentSession().createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.role = :role", Long.class);
        query.setParameter("role", role);
        return query.uniqueResult();
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        Query<Long> query = getCurrentSession().createQuery(
                "SELECT COUNT(u) FROM User u WHERE u.status = 'ACTIVE'", Long.class);
        return query.uniqueResult();
    }
}
