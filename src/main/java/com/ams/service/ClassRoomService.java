package com.ams.service;

import com.ams.model.ClassRoom;
import com.ams.model.User;
import java.util.List;

public interface ClassRoomService {
    ClassRoom createClassRoom(ClassRoom classRoom);
    void updateClassRoom(ClassRoom classRoom);
    void deleteClassRoom(ClassRoom classRoom);
    void enrollStudent(ClassRoom classRoom, User student);
    void removeStudent(ClassRoom classRoom, User student);
    List<ClassRoom> findClassRoomsByTeacher(User teacher);
    List<ClassRoom> findClassRoomsByStudent(User student);
    List<ClassRoom> findByAcademicYear(String academicYear);
    List<ClassRoom> getAllClassRooms();
    double getClassAverageGrade(ClassRoom classRoom);
    int getAssignmentCount(ClassRoom classRoom);
} 