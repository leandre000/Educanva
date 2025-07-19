package com.ams.service.impl;

import com.ams.dao.AssignmentDAO;
import com.ams.dao.SubmissionDAO;
import com.ams.model.Assignment;
import com.ams.model.ClassRoom;
import com.ams.model.Submission;
import com.ams.model.User;
import com.ams.service.AssignmentService;
import com.ams.service.NotificationService;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

import org.springframework.web.multipart.MultipartFile;

public class AssignmentServiceImpl implements AssignmentService {
    private final AssignmentDAO assignmentDAO;
    private final SubmissionDAO submissionDAO;
    private final NotificationService notificationService;

    public AssignmentServiceImpl(AssignmentDAO assignmentDAO, 
                               SubmissionDAO submissionDAO,
                               NotificationService notificationService) {
        this.assignmentDAO = assignmentDAO;
        this.submissionDAO = submissionDAO;
        this.notificationService = notificationService;
    }

    @Override
    public List<Assignment> getAllAssignments() {
        return assignmentDAO.findAll();
    }

    @Override
    public Assignment getAssignmentById(Long id) {
        return assignmentDAO.findById(id)
            .orElseThrow(() -> new RuntimeException("Assignment not found with id: " + id));
    }

    @Override
    public Assignment saveAssignment(Assignment assignment) {
        assignment.setDueDate(new Timestamp(System.currentTimeMillis()));
        Assignment savedAssignment = assignmentDAO.save(assignment);
        notificationService.notifyNewAssignment(savedAssignment);
        return savedAssignment;
    }

    @Override
    public Assignment updateAssignment(Assignment assignment) {
        // Verify assignment exists
        Assignment existingAssignment = getAssignmentById(assignment.getId());
        
        // Update the assignment
        Assignment updatedAssignment = assignmentDAO.save(assignment);
        
        // Notify relevant parties
        notificationService.notifyAssignmentUpdate(updatedAssignment);
        
        return updatedAssignment;
    }

    @Override
    public void deleteAssignment(Long id) {
        Assignment assignment = getAssignmentById(id);
        assignmentDAO.delete(assignment);
        notificationService.notifyAssignmentCancellation(assignment);
    }

    @Override
    public List<Assignment> getAssignmentsByTeacher(Long teacherId) {
        return assignmentDAO.findByClassRoomTeacherId(teacherId);
    }

    @Override
    public List<Assignment> getAssignmentsByStudent(Long studentId) {
        return assignmentDAO.findByStudentId(studentId);
    }

    @Override
    public List<Assignment> getAssignmentsByClassRoom(Long classRoomId) {
        ClassRoom classRoom = new ClassRoom();
        classRoom.setId(classRoomId);
        return assignmentDAO.findByClassRoom(classRoom);
    }

    @Override
    public long countSubmissionsByAssignment(Long assignmentId) {
        return submissionDAO.countByAssignmentId(assignmentId);
    }

    @Override
    public double getAverageScoreByAssignment(Long assignmentId) {
        try {
            Assignment assignment = getAssignmentById(assignmentId);
            return submissionDAO.getAverageScoreByAssignmentId(assignmentId);
        } catch (Exception e) {
            throw new RuntimeException("Error calculating average score for assignment: " + e.getMessage());
        }
    }

    @Override
    public Submission submitAssignment(Assignment assignment, User student, MultipartFile file) {
        Submission submission = new Submission();
        submission.setAssignment(assignment);
        submission.setStudent(student);
        submission.setSubmissionDate(new Timestamp(System.currentTimeMillis()));
        
        // Handle file upload logic here
        // TODO: Implement file storage logic
        
        Submission savedSubmission = submissionDAO.save(submission);
        notificationService.notifyTeacherNewSubmission(savedSubmission);
        return savedSubmission;
    }
} 