package com.ams.service;

import com.ams.model.Course;
import com.ams.model.User;
import java.util.List;
import java.util.Optional;

public interface CourseService {
    Course createCourse(Course course);
    void updateCourse(Course course);
    void deleteCourse(Long courseId); // Modified to use courseId instead of Course object
    void enrollStudent(Course course, User student);
    void unenrollStudent(Course course, User student);
    void assignTeacher(Course course, User teacher);
    List<Course> findCoursesByTeacher(User teacher);
    List<Course> findCoursesByStudent(User student);
    Optional<Course> findByCode(String code);
    List<Course> getAllCourses();
    Course getCourseById(Long courseId) throws Exception;
    void assignTeacherToCourse(Course course, User teacher);
}
