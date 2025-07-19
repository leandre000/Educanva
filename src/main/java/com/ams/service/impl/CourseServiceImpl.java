package com.ams.service.impl;

import com.ams.dao.CourseDAO;
import com.ams.model.Course;
import com.ams.model.User;
import com.ams.service.CourseService;
import com.ams.service.NotificationService;
import com.ams.util.HibernateUtil;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class CourseServiceImpl implements CourseService {
    private final CourseDAO courseDAO;
    private final NotificationService notificationService;

    public CourseServiceImpl(CourseDAO courseDAO, NotificationService notificationService) {
        this.courseDAO = courseDAO;
        this.notificationService = notificationService;
    }

    @Override
    public Course createCourse(Course course) {
        return courseDAO.save(course);
    }

    @Override
    public void updateCourse(Course course) {
        courseDAO.update(course);
    }

    @Override
    public void deleteCourse(Long courseId) {
        courseDAO.findById(courseId).ifPresent(courseDAO::delete);
    }
    // In CourseServiceImpl.java
    @Override
    public Course getCourseById(Long courseId) throws Exception {
        Optional<Course> optionalCourse = courseDAO.findById(courseId);  // Get Optional<Course> from DAO
        return optionalCourse.orElseThrow(() -> new Exception("Course not found with ID: " + courseId));  // Extract Course or throw exception if not present
    }

    @Override
    public void assignTeacherToCourse(Course course, User teacher) {
        // Logic for assigning a teacher to a course
        course.setTeacher(teacher); // Assuming Course has a teacher field
        courseDAO.save(course); // Save the course with the assigned teacher
    }



    @Override
    public void enrollStudent(Course course, User student) {
        course.getUsers().add(student);
        courseDAO.update(course);
        notificationService.notifyCourseEnrollment(student, course);
    }

    @Override
    public void unenrollStudent(Course course, User student) {
        course.getUsers().remove(student);
        courseDAO.update(course);
    }

    @Override
    public void assignTeacher(Course course, User teacher) {
        course.getUsers().add(teacher);
        courseDAO.update(course);
        notificationService.notifyCourseEnrollment(teacher, course);
    }

    @Override
    public List<Course> findCoursesByTeacher(User teacher) {
        return courseDAO.findByTeacher(teacher);
    }

    @Override
    public List<Course> findCoursesByStudent(User student) {
        return courseDAO.findByStudent(student);
    }

    @Override
    public Optional<Course> findByCode(String code) {
        return courseDAO.findByCode(code);
    }

    @Override
    public List<Course> getAllCourses() {
        return courseDAO.findAll();
    }
}
