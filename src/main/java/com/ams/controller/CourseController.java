package com.ams.controller;

import com.ams.model.Course;
import com.ams.model.User;
import com.ams.service.CourseService;
import com.ams.service.UserService;
import com.ams.service.impl.CourseServiceImpl;
import lombok.SneakyThrows;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.ams.service.impl.UserServiceImpl;
import com.ams.dao.impl.CourseDAOImpl;
import com.ams.service.impl.NotificationServiceImpl;
import com.ams.dao.impl.NotificationDAOImpl;
import com.ams.dao.impl.UserDAOImpl;
import com.ams.service.impl.EmailServiceImpl;
import org.springframework.security.crypto.password.PasswordEncoder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.ArrayList;

@WebServlet("/course/*")
public class CourseController extends HttpServlet {
    private static final String PATH_LIST = "/list";
    private static final String PATH_CREATE = "/create";
    private static final String PATH_EDIT = "/edit";
    private static final String PATH_ENROLL = "/enroll";
    private static final String PATH_DELETE = "/delete";
    private static final String PATH_UPDATE = "/update";
    private static final String PATH_ASSIGN_TEACHER = "/assign-teacher";

    private final CourseService courseService;
    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final UserService userService;

    public CourseController() {
        this.courseService = new CourseServiceImpl(
                new CourseDAOImpl(),
                new NotificationServiceImpl(new NotificationDAOImpl())
        );
        this.userService = new UserServiceImpl(new UserDAOImpl(), new EmailServiceImpl(), passwordEncoder);
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        User user = getAuthenticatedUser(request, response);
        if (user == null) return;

        switch (path) {
            case PATH_LIST:
                listCourses(request, response);
                break;
            case PATH_CREATE:
                authorizeAdmin(user, response);
                showCreateForm(request, response);
                break;
            case PATH_EDIT:
                authorizeAdmin(user, response);
                showEditForm(request, response);
                break;
            case PATH_ENROLL:
                authorizeStudent(user, response);
                showEnrollForm(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @SneakyThrows
    private void updateCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long courseId = Long.valueOf(request.getParameter("id"));
        String code = request.getParameter("code");
        String name = request.getParameter("name");
        String description = request.getParameter("description");

        Course course = courseService.getCourseById(courseId);
        if (course == null) {
            request.setAttribute("error", "Course not found.");
            request.getRequestDispatcher("/WEB-INF/views/admin/list-courses.jsp").forward(request, response);
            return;
        }

        // Update course details
        course.setCode(code);
        course.setName(name);
        course.setDescription(description);

        try {
            courseService.updateCourse(course);
            response.sendRedirect(request.getContextPath() + "/course/list?success=updated");
        } catch (Exception e) {
            request.setAttribute("error", "Failed to update course: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/edit-course.jsp").forward(request, response);
        }
    }

    private void enrollInCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long courseId = Long.valueOf(request.getParameter("courseId"));
        User user = (User) request.getSession().getAttribute("user");

        // Assuming the user is a student
        if (user != null && user.getRole() == User.UserRole.STUDENT) {
            try {
                Course course = courseService.getCourseById(courseId);
                // Assuming you have a method to enroll the student
                courseService.enrollStudent(course, user);

                response.sendRedirect(request.getContextPath() + "/course/list?success=enrolled");
            } catch (Exception e) {
                request.setAttribute("error", "Failed to enroll in course: " + e.getMessage());
                request.getRequestDispatcher("/WEB-INF/views/student/list-courses.jsp").forward(request, response);
            }
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You must be a student to enroll.");
        }
    }

    private void assignTeacher(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Long courseId = Long.valueOf(request.getParameter("courseId"));
        Long teacherId = Long.valueOf(request.getParameter("teacherId"));
        User user = (User) request.getSession().getAttribute("user");

        // Ensure that the user is an ADMIN
        if (user != null && user.getRole() == User.UserRole.ADMIN) {
            try {
                Course course = courseService.getCourseById(courseId);
                User teacher = userService.getUserById(teacherId);

                if (course != null && teacher != null && teacher.getRole() == User.UserRole.TEACHER) {
                    // Assign the teacher to the course
                    courseService.assignTeacherToCourse(course, teacher);
                    response.sendRedirect(request.getContextPath() + "/course/list?success=teacherAssigned");
                } else {
                    request.setAttribute("error", "Invalid course or teacher.");
                    request.getRequestDispatcher("/WEB-INF/views/admin/list-courses.jsp").forward(request, response);
                }
            } catch (Exception e) {
                request.setAttribute("error", "Failed to assign teacher: " + e.getMessage());
                request.getRequestDispatcher("/WEB-INF/views/admin/list-courses.jsp").forward(request, response);
            }
        } else {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "You must be an admin to assign a teacher.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        User user = getAuthenticatedUser(request, response);
        if (user == null) return;

        switch (path) {
            case PATH_CREATE:
                authorizeAdmin(user, response);
                createCourse(request, response);
                break;
            case PATH_UPDATE:
                authorizeAdmin(user, response);
                updateCourse(request, response);
                break;
            case PATH_DELETE:
                authorizeAdmin(user, response);
                deleteCourse(request, response);
                break;
            case PATH_ENROLL:
                authorizeStudent(user, response);
                enrollInCourse(request, response);
                break;
            case PATH_ASSIGN_TEACHER:
                authorizeAdmin(user, response);
                assignTeacher(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listCourses(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        User user = getAuthenticatedUser(request, response);
        if (user == null) return;

        List<Course> courses = new ArrayList<>();
        switch (user.getRole()) {
            case ADMIN:
                courses = courseService.getAllCourses();
                request.setAttribute("courses", courses);
                request.getRequestDispatcher("/WEB-INF/views/admin/list-courses.jsp").forward(request, response);
                break;
            case TEACHER:
                courses = courseService.findCoursesByTeacher(user);
                request.setAttribute("courses", courses);
                request.getRequestDispatcher("/WEB-INF/views/teacher/list-courses.jsp").forward(request, response);
                break;
            case STUDENT:
                courses = courseService.findCoursesByStudent(user);
                request.setAttribute("courses", courses);
                request.getRequestDispatcher("/WEB-INF/views/student/list-courses.jsp").forward(request, response);
                break;
        }
    }

    private void createCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Course course = new Course();
        course.setCode(request.getParameter("code"));
        course.setName(request.getParameter("name"));
        course.setDescription(request.getParameter("description"));

        try {
            courseService.createCourse(course);
            response.sendRedirect(request.getContextPath() + PATH_LIST + "?success=created");
        } catch (Exception e) {
            request.setAttribute("error", "Failed to create course: " + e.getMessage());
            showCreateForm(request, response);
        }
    }

    private void deleteCourse(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String courseIdParam = request.getParameter("id");

        if (courseIdParam == null || courseIdParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Course ID is required.");
            return;
        }

        try {
            Long courseId = Long.parseLong(courseIdParam);
            courseService.deleteCourse(courseId);
            response.sendRedirect(request.getContextPath() + PATH_LIST + "?success=deleted");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid course ID format.");
        } catch (Exception e) {
            request.setAttribute("error", "Failed to delete course: " + e.getMessage());
            request.getRequestDispatcher("/WEB-INF/views/admin/list-courses.jsp").forward(request, response);
        }
    }

    private User getAuthenticatedUser(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        User user = (User) request.getSession().getAttribute("user");
        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login?error=unauthorized");
            return null;
        }
        return user;
    }

    private void authorizeAdmin(User user, HttpServletResponse response) throws IOException {
        if (user.getRole() != User.UserRole.ADMIN) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    private void authorizeStudent(User user, HttpServletResponse response) throws IOException {
        if (user.getRole() != User.UserRole.STUDENT) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    private void showCreateForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/admin/create-course.jsp").forward(request, response);
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Implementation details...
    }

    private void showEnrollForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Implementation details...
    }
}