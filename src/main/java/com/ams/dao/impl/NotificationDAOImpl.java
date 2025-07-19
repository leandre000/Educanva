package com.ams.dao.impl;

import com.ams.dao.NotificationDAO;
import com.ams.model.Notification;
import com.ams.model.NotificationType;
import com.ams.model.User;
import com.ams.util.HibernateUtil;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.hibernate.query.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.persistence.criteria.CriteriaBuilder;
import javax.persistence.criteria.CriteriaQuery;
import javax.persistence.criteria.Root;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public class NotificationDAOImpl implements NotificationDAO {

    @Autowired
    private SessionFactory sessionFactory;

    private Session getCurrentSession() {
        return sessionFactory.getCurrentSession();
    }

    @Override
    public Notification save(Notification notification) {
        getCurrentSession().saveOrUpdate(notification);
        return notification;
    }

    @Override
    public Optional<Notification> findById(Long id) {
        return Optional.ofNullable(getCurrentSession().get(Notification.class, id));
    }

    @Override
    public List<Notification> findAll() {
        CriteriaBuilder cb = getCurrentSession().getCriteriaBuilder();
        CriteriaQuery<Notification> cq = cb.createQuery(Notification.class);
        Root<Notification> root = cq.from(Notification.class);
        cq.select(root);
        return getCurrentSession().createQuery(cq).getResultList();
    }

    @Override
    public void delete(Notification notification) {
        getCurrentSession().delete(notification);
    }

    @Override
    public void deleteById(Long id) {
        Notification notification = getCurrentSession().get(Notification.class, id);
        if (notification != null) {
            getCurrentSession().delete(notification);
        }
    }

    @Override
    public List<Notification> findByUserId(Long userId) {
        Query<Notification> query = getCurrentSession().createQuery(
            "FROM Notification n WHERE n.user.id = :userId ORDER BY n.createdAt DESC",
            Notification.class
        );
        query.setParameter("userId", userId);
        return query.getResultList();
    }

    @Override
    public List<Notification> findUnreadByUserId(Long userId) {
        Query<Notification> query = getCurrentSession().createQuery(
            "FROM Notification n WHERE n.user.id = :userId AND n.readAt IS NULL ORDER BY n.createdAt DESC",
            Notification.class
        );
        query.setParameter("userId", userId);
        return query.getResultList();
    }

    @Override
    public void markAsRead(Long notificationId) {
        Query<?> query = getCurrentSession().createQuery(
            "UPDATE Notification n SET n.readAt = :now WHERE n.id = :id AND n.readAt IS NULL"
        );
        query.setParameter("now", Timestamp.valueOf(LocalDateTime.now()));
        query.setParameter("id", notificationId);
        query.executeUpdate();
    }

    @Override
    public void markAllAsRead(User user) {
        Query<?> query = getCurrentSession().createQuery(
            "UPDATE Notification n SET n.readAt = :now WHERE n.user = :user AND n.readAt IS NULL"
        );
        query.setParameter("now", Timestamp.valueOf(LocalDateTime.now()));
        query.setParameter("user", user);
        query.executeUpdate();
    }

    @Override
    public Notification createNotification(String message, String type, Long userId) {
        Notification notification = new Notification();
        notification.setMessage(message);
        notification.setType(NotificationType.valueOf(type));
        User user = getCurrentSession().get(User.class, userId);
        notification.setUser(user);
        notification.setCreatedAt(Timestamp.valueOf(LocalDateTime.now()));
        getCurrentSession().save(notification);
        return notification;
    }

    @Override
    public List<Notification> findByType(String type) {
        Query<Notification> query = getCurrentSession().createQuery(
            "FROM Notification n WHERE n.type = :type ORDER BY n.createdAt DESC",
            Notification.class
        );
        query.setParameter("type", NotificationType.valueOf(type));
        return query.getResultList();
    }

    @Override
    public long countUnreadByUserId(Long userId) {
        Query<Long> query = getCurrentSession().createQuery(
            "SELECT COUNT(n) FROM Notification n WHERE n.user.id = :userId AND n.readAt IS NULL",
            Long.class
        );
        query.setParameter("userId", userId);
        return query.uniqueResult();
    }
} 