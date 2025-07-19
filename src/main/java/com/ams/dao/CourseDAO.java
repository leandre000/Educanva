package com.ams.dao;

import com.ams.model.Course;
import com.ams.model.User;
import java.util.List;
import java.util.Optional;

public interface CourseDAO extends GenericDAO<Course> {
    Optional<Course> findByCode(String code);
    List<Course> findByTeacher(User teacher);
    List<Course> findByStudent(User student);
} 