package com.ams.model;

/**
 * Enum representing different types of notifications in the system.
 */
public enum NotificationType {
    // Assignment related notifications
    ASSIGNMENT_CREATED("New Assignment Created"),
    ASSIGNMENT_UPDATED("Assignment Updated"),
    ASSIGNMENT_CANCELLED("Assignment Cancelled"),
    ASSIGNMENT_SUBMITTED("Assignment Submitted"),
    SUBMISSION_RECEIVED("Submission Received"),
    MARKS_UPDATED("Marks Updated"),
    
    // Course and Class related notifications
    COURSE_UPDATED("Course Updated"),
    CLASS_UPDATED("Class Updated"),
    
    // Communication related notifications
    CLARIFICATION_REQUEST("Clarification Requested"),
    
    // General notifications
    SYSTEM_NOTIFICATION("System Notification");

    private final String displayName;

    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
} 