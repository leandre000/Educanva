package com.ams.service;

import com.ams.model.Assignment;
import com.ams.model.ClassRoom;
import com.ams.model.Submission;
import com.ams.model.User;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface AssignmentService {
    List<Assignment> getAllAssignments();
    
    Assignment getAssignmentById(Long id);
    
    Assignment saveAssignment(Assignment assignment);
    
    Assignment updateAssignment(Assignment assignment);
    
    void deleteAssignment(Long id);
    
    Submission submitAssignment(Assignment assignment, User student, MultipartFile file);
    
    List<Assignment> getAssignmentsByTeacher(Long teacherId);
    
    List<Assignment> getAssignmentsByClassRoom(Long classRoomId);
    
    List<Assignment> getAssignmentsByStudent(Long studentId);
    
    long countSubmissionsByAssignment(Long assignmentId);
    
    double getAverageScoreByAssignment(Long assignmentId);
} 