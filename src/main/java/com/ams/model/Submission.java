package com.ams.model;

import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.*;
import java.util.Date;

@Data
@Entity
@Table(name = "submissions")
public class Submission {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignment_id", nullable = false)
    private Assignment assignment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "submission_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date submissionDate;

    @Column(name = "file_path")
    private String filePath;

    private Double score;

    @Column(columnDefinition = "TEXT")
    private String feedback;

    @Enumerated(EnumType.STRING)
    private SubmissionStatus status = SubmissionStatus.DRAFT;

    // Audit fields
    @CreationTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "created_date", updatable = false)
    private Date createdDate;

    @UpdateTimestamp
    @Temporal(TemporalType.TIMESTAMP)
    @Column(name = "last_modified_date")
    private Date lastModifiedDate;

    @Column(name = "graded_by")
    private String gradedBy;

    @Column(name = "graded_date")
    @Temporal(TemporalType.TIMESTAMP)
    private Date gradedDate;

    @PrePersist
    protected void onCreate() {
        submissionDate = new Date();
        status = SubmissionStatus.SUBMITTED;
    }

    public boolean isLate() {
        if (assignment == null || assignment.getDueDate() == null || submissionDate == null) {
            return false;
        }
        return submissionDate.after(assignment.getDueDate());
    }

    public boolean isGraded() {
        return score != null;
    }

    public void grade(Double score, String feedback, String gradedBy) {
        this.score = score;
        this.feedback = feedback;
        this.gradedBy = gradedBy;
        this.gradedDate = new Date();
        this.status = SubmissionStatus.GRADED;
    }

    public void submit(String filePath) {
        this.filePath = filePath;
        this.submissionDate = new Date();
        this.status = SubmissionStatus.SUBMITTED;
    }

    public boolean canBeGraded() {
        return status == SubmissionStatus.SUBMITTED;
    }

    public boolean canBeEdited() {
        return status == SubmissionStatus.DRAFT || 
               (status == SubmissionStatus.SUBMITTED && !isLate() && !isGraded());
    }
} 