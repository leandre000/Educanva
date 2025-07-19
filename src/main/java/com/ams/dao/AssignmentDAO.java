package com.ams.dao;

import com.ams.model.Assignment;
import com.ams.model.ClassRoom;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Date;

@Repository
public interface AssignmentDAO {
    
    // Basic CRUD Operations
    Assignment save(Assignment assignment);
    List<Assignment> findByClassRoomTeacherId(Long teacherId);

    Optional<Assignment> findById(Long id);
    
    List<Assignment> findAll();
    
    void delete(Assignment assignment);
    
    void deleteById(Long id);
    
    // Custom queries
    List<Assignment> findByDueDateBefore(Date date);
    
    List<Assignment> findByDueDateAfter(Date date);
    
    List<Assignment> findByCourseId(Long courseId);
    List<Assignment> findByClassRoom(ClassRoom classRoom);
    Double getAverageScoreByClassRoomId(Long classRoomId);
    
    List<Assignment> findByInstructorId(Long instructorId);
    
    List<Assignment> findByStatus(String status);
    
    List<Assignment> findByStudentId(Long studentId);
    
    Long countByCourseId(Long courseId);
    
    List<Assignment> findByTitleContaining(String query);
    
    List<Assignment> findBySubmissionDateBetween(Date startDate, Date endDate);
    Long countSubmittedAssignmentsByClassRoomId(Long classRoomId);
    List<Assignment> findPendingAssignments(ClassRoom classRoom);



    // Batch operations
    void saveAll(List<Assignment> assignments);
    
    // Statistics
    Double getAverageScoreByCourseId(Long courseId);
    
    Long countSubmittedAssignmentsByCourseId(Long courseId);
} 