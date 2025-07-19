package com.ams.service.impl;

import com.ams.dao.ClassRoomDAO;
import com.ams.dao.AssignmentDAO;
import com.ams.dao.SubmissionDAO;
import com.ams.model.ClassRoom;
import com.ams.model.User;
import com.ams.service.ClassRoomService;
import com.ams.service.NotificationService;

import java.util.List;

public class ClassRoomServiceImpl implements ClassRoomService {
    private final ClassRoomDAO classRoomDAO;
    private final AssignmentDAO assignmentDAO;
    private final SubmissionDAO submissionDAO;
    private final NotificationService notificationService;

    public ClassRoomServiceImpl(ClassRoomDAO classRoomDAO, 
                              AssignmentDAO assignmentDAO,
                              SubmissionDAO submissionDAO,
                              NotificationService notificationService) {
        this.classRoomDAO = classRoomDAO;
        this.assignmentDAO = assignmentDAO;
        this.submissionDAO = submissionDAO;
        this.notificationService = notificationService;
    }

    @Override
    public ClassRoom createClassRoom(ClassRoom classRoom) {
        return classRoomDAO.save(classRoom);
    }

    @Override
    public void updateClassRoom(ClassRoom classRoom) {
        classRoomDAO.update(classRoom);
    }

    @Override
    public void deleteClassRoom(ClassRoom classRoom) {
        classRoomDAO.delete(classRoom);
    }

    @Override
    public void enrollStudent(ClassRoom classRoom, User student) {
        classRoom.getStudents().add(student);
        classRoomDAO.update(classRoom);
        notificationService.notifyClassEnrollment(student, classRoom);
    }

    @Override
    public void removeStudent(ClassRoom classRoom, User student) {
        classRoom.getStudents().remove(student);
        classRoomDAO.update(classRoom);
    }

    @Override
    public List<ClassRoom> findClassRoomsByTeacher(User teacher) {
        return classRoomDAO.findByTeacher(teacher);
    }

    @Override
    public List<ClassRoom> findClassRoomsByStudent(User student) {
        return classRoomDAO.findByStudent(student);
    }

    @Override
    public List<ClassRoom> findByAcademicYear(String academicYear) {
        return classRoomDAO.findByAcademicYear(academicYear);
    }

    public List<ClassRoom> getClassRoomsByStudent(User student) {
        return classRoomDAO.findByStudent(student);
    }


    @Override
    public List<ClassRoom> getAllClassRooms() {
        return classRoomDAO.findAll();
    }

    @Override
    public double getClassAverageGrade(ClassRoom classRoom) {
        // Calculate average grade for all assignments in the classroom
        var assignments = assignmentDAO.findByClassRoom(classRoom);
        if (assignments.isEmpty()) {
            return 0.0;
        }

        double totalGrade = 0.0;
        int totalSubmissions = 0;

        for (var assignment : assignments) {
            var submissions = submissionDAO.findByAssignment(assignment);
            for (var submission : submissions) {
                if (submission.getScore() != null) {
                    totalGrade += submission.getScore();
                    totalSubmissions++;
                }
            }
        }

        return totalSubmissions > 0 ? totalGrade / totalSubmissions : 0.0;
    }

    @Override
    public int getAssignmentCount(ClassRoom classRoom) {
        return assignmentDAO.findByClassRoom(classRoom).size();
    }
} 