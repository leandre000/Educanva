package com.ams.model;

/**
 * Enum representing the different states a submission can be in.
 */
public enum SubmissionStatus {
    DRAFT("Draft"),
    SUBMITTED("Submitted"),
    LATE("Late Submission"),
    GRADED("Graded"),
    RETURNED("Returned"),
    RESUBMIT_REQUESTED("Resubmission Requested");

    private final String displayName;

    SubmissionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
} 