package com.ams.dao;

import com.ams.model.Notification;
import com.ams.model.User;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface NotificationDAO {
    Notification save(Notification notification);
    
    Optional<Notification> findById(Long id);
    
    List<Notification> findAll();
    
    void delete(Notification notification);
    
    void deleteById(Long id);
    
    List<Notification> findByUserId(Long userId);
    
    List<Notification> findUnreadByUserId(Long userId);
    
    void markAsRead(Long notificationId);
    
    void markAllAsRead(User user);
    
    Notification createNotification(String message, String type, Long userId);
    
    List<Notification> findByType(String type);
    
    long countUnreadByUserId(Long userId);
}