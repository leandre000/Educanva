package com.ams.dao;

import com.ams.model.Assignment;
import com.ams.model.Submission;
import com.ams.model.User;
import java.util.List;

public interface SubmissionDAO extends GenericDAO<Submission> {
    List<Submission> findByAssignment(Assignment assignment);
    List<Submission> findByStudent(User student);
    List<Submission> findByAssignmentAndStudent(Assignment assignment, User student);
    List<Submission> findPendingGrading(User teacher);
    long countByAssignmentId(Long assignmentId);
    Double getAverageScoreByAssignmentId(Long assignmentId);
} 