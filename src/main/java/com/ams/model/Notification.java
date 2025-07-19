package com.ams.model;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.sql.Timestamp;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private NotificationType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "read_at")
    private LocalDateTime readAt;

    @Column(name = "is_high_priority")
    private boolean highPriority;

    @Column(name = "action_url")
    private String actionUrl;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public boolean isUnread() {
        return readAt == null;
    }

    public void markAsRead() {
        this.readAt = LocalDateTime.now();
    }

    public boolean isHighPriority() {
        return highPriority;
    }

    // Factory method for system notifications
    public static Notification createSystemNotification(String message, NotificationType type) {
        return Notification.builder()
                .message(message)
                .type(type)
                .highPriority(true)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // Factory method for user notifications
    public static Notification createUserNotification(String message, NotificationType type, User user) {
        return Notification.builder()
                .message(message)
                .type(type)
                .user(user)
                .createdAt(LocalDateTime.now())
                .build();
    }

    // Additional helper methods
    public String getDisplayMessage() {
        return String.format("%s: %s", type.getDisplayName(), message);
    }

    public boolean isSystemNotification() {
        return user == null;
    }

    public void setCreatedAt(Timestamp timestamp) {
        this.createdAt = timestamp != null ? timestamp.toLocalDateTime() : null;
    }

    public void setReadAt(Timestamp timestamp) {
        this.readAt = timestamp != null ? timestamp.toLocalDateTime() : null;
    }

    public Timestamp getCreatedAtAsTimestamp() {
        return createdAt != null ? Timestamp.valueOf(createdAt) : null;
    }

    public Timestamp getReadAtAsTimestamp() {
        return readAt != null ? Timestamp.valueOf(readAt) : null;
    }

    // Alias method for backward compatibility
    public void setNotificationType(NotificationType notificationType) {
        this.type = notificationType;
    }

    public NotificationType getNotificationType() {
        return this.type;
    }
} 