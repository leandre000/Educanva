package com.ams.dao;

import com.ams.model.Assignment;
import com.ams.model.ClassRoom;
import com.ams.model.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassRoomDAO {
    // Basic CRUD Operations
    ClassRoom save(ClassRoom classRoom);
    
    Optional<ClassRoom> findById(Long id);
    
    List<ClassRoom> findAll();
    void update(ClassRoom classRoom);
    List<Assignment> findByClassRoomTeacherId(Long teacherId);
    List<ClassRoom> findByTeacher(User teacher);
    List<ClassRoom> findByStudent(User student);
    
    void delete(ClassRoom classRoom);
    
    void deleteById(Long id);
    
    // Custom queries
    List<ClassRoom> findByTeacherId(Long teacherId);
    
    List<ClassRoom> findByStudentId(Long studentId);
    
    List<ClassRoom> findByName(String name);
    
    List<ClassRoom> findByNameContaining(String keyword);
    
    List<ClassRoom> findBySubject(String subject);
    
    List<ClassRoom> findActiveClassRooms();
    
    List<ClassRoom> findByAcademicYear(String year);
    
    long countByTeacherId(Long teacherId);
    
    boolean existsByNameAndAcademicYear(String name, String academicYear);
    
    List<ClassRoom> findByTeacherIdAndStatus(Long teacherId, String status);
} 