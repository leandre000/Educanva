package com.ams.controller;

import com.ams.dao.*;
import com.ams.model.ClassRoom;
import com.ams.model.User;
import com.ams.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/classrooms")
public class ClassRoomController {

    private final ClassRoomDAO classRoomDAO;
    private final AssignmentDAO assignmentDAO;
    private final SubmissionDAO submissionDAO;
    private final NotificationDAO notificationDAO;
    private final UserDAO userDAO;

    @Autowired
    public ClassRoomController(ClassRoomDAO classRoomDAO,
                             AssignmentDAO assignmentDAO,
                             SubmissionDAO submissionDAO,
                             NotificationDAO notificationDAO,
                             UserDAO userDAO) {
        this.classRoomDAO = classRoomDAO;
        this.assignmentDAO = assignmentDAO;
        this.submissionDAO = submissionDAO;
        this.notificationDAO = notificationDAO;
        this.userDAO = userDAO;
    }

    @GetMapping
    public String listClassRooms(Model model) {
        String username = SecurityUtil.getCurrentUsername();
        User currentUser = userDAO.findByUsername(username).orElse(null);
        
        if (currentUser != null) {
            List<ClassRoom> classRooms;
            if (currentUser.getRole() == User.UserRole.TEACHER) {
                classRooms = classRoomDAO.findByTeacherId(currentUser.getId().longValue());
            } else if (currentUser.getRole() == User.UserRole.STUDENT) {
                classRooms = classRoomDAO.findByStudentId(currentUser.getId().longValue());
            } else {
                classRooms = classRoomDAO.findAll();
            }
            model.addAttribute("classRooms", classRooms);
        }
        
        return "classrooms/list";
    }

    @GetMapping("/{id}")
    public String viewClassRoom(@PathVariable Long id, Model model) {
        classRoomDAO.findById(id).ifPresent(classRoom -> {
            model.addAttribute("classRoom", classRoom);
            model.addAttribute("assignments", assignmentDAO.findByCourseId(id));
            model.addAttribute("students", classRoom.getStudents());
        });
        return "classrooms/view";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("classRoom", new ClassRoom());
        return "classrooms/form";
    }

    @PostMapping
    public String createClassRoom(@ModelAttribute ClassRoom classRoom, RedirectAttributes redirectAttributes) {
        try {
            String username = SecurityUtil.getCurrentUsername();
            userDAO.findByUsername(username).ifPresent(teacher -> {
                classRoom.setTeacher(teacher);
                classRoomDAO.save(classRoom);
                
                // Create notification for new classroom
                notificationDAO.createNotification(
                    "New classroom created: " + classRoom.getName(),
                    "CLASSROOM_CREATED",
                    teacher.getId().longValue()
                );
            });
            
            redirectAttributes.addFlashAttribute("success", "Classroom created successfully!");
            return "redirect:/classrooms";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error creating classroom: " + e.getMessage());
            return "redirect:/classrooms/new";
        }
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        classRoomDAO.findById(id).ifPresent(classRoom -> 
            model.addAttribute("classRoom", classRoom));
        return "classrooms/form";
    }

    @PostMapping("/{id}")
    public String updateClassRoom(@PathVariable Long id, 
                                @ModelAttribute ClassRoom classRoom,
                                RedirectAttributes redirectAttributes) {
        try {
            classRoomDAO.findById(id).ifPresent(existing -> {
                classRoom.setId(id);
                classRoom.setTeacher(existing.getTeacher());
                classRoom.setStudents(existing.getStudents());
                classRoomDAO.save(classRoom);
                
                // Notify about update
                notificationDAO.createNotification(
                    "Classroom updated: " + classRoom.getName(),
                    "CLASSROOM_UPDATED",
                    existing.getTeacher().getId().longValue()
                );
            });
            
            redirectAttributes.addFlashAttribute("success", "Classroom updated successfully!");
            return "redirect:/classrooms/" + id;
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating classroom: " + e.getMessage());
            return "redirect:/classrooms/" + id + "/edit";
        }
    }

    @DeleteMapping("/{id}")
    public String deleteClassRoom(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            classRoomDAO.deleteById(id);
            redirectAttributes.addFlashAttribute("success", "Classroom deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting classroom: " + e.getMessage());
        }
        return "redirect:/classrooms";
    }

    @PostMapping("/{id}/students")
    public String addStudent(@PathVariable Long id, 
                           @RequestParam Long studentId,
                           RedirectAttributes redirectAttributes) {
        try {
            classRoomDAO.findById(id).ifPresent(classRoom -> {
                userDAO.findById(studentId).ifPresent(student -> {
                    classRoom.getStudents().add(student);
                    classRoomDAO.save(classRoom);
                    
                    // Notify about new student
                    notificationDAO.createNotification(
                        "New student added to " + classRoom.getName(),
                        "STUDENT_ADDED",
                        classRoom.getTeacher().getId().longValue()
                    );
                });
            });
            
            redirectAttributes.addFlashAttribute("success", "Student added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding student: " + e.getMessage());
        }
        return "redirect:/classrooms/" + id;
    }

    @DeleteMapping("/{id}/students/{studentId}")
    public String removeStudent(@PathVariable Long id,
                              @PathVariable Long studentId,
                              RedirectAttributes redirectAttributes) {
        try {
            classRoomDAO.findById(id).ifPresent(classRoom -> {
                userDAO.findById(studentId).ifPresent(student -> {
                    classRoom.getStudents().remove(student);
                    classRoomDAO.save(classRoom);
                    
                    // Notify about student removal
                    notificationDAO.createNotification(
                        "Student removed from " + classRoom.getName(),
                        "STUDENT_REMOVED",
                        classRoom.getTeacher().getId().longValue()
                    );
                });
            });
            
            redirectAttributes.addFlashAttribute("success", "Student removed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error removing student: " + e.getMessage());
        }
        return "redirect:/classrooms/" + id;
    }

    @GetMapping("/search")
    public String searchClassRooms(@RequestParam String keyword, Model model) {
        model.addAttribute("classRooms", classRoomDAO.findByNameContaining(keyword));
        return "classrooms/list";
    }

    @GetMapping("/academic-year/{year}")
    public String getClassRoomsByYear(@PathVariable String year, Model model) {
        model.addAttribute("classRooms", classRoomDAO.findByAcademicYear(year));
        return "classrooms/list";
    }

    @GetMapping("/teacher/{teacherId}")
    public List<ClassRoom> getClassRoomsByTeacherId(@PathVariable Long teacherId) {
        return classRoomDAO.findByTeacherId(teacherId);
    }

    @GetMapping("/student/{studentId}")
    public List<ClassRoom> getClassRoomsByStudentId(@PathVariable Long studentId) {
        return classRoomDAO.findByStudentId(studentId);
    }

    public void createNotification(String message, String type, Long userId) {
        notificationDAO.createNotification(message, type, userId);
    }

    // Example method where the conversion is needed
    public void someMethod(Integer integerId) {
        Long longId = integerId.longValue(); // Convert Integer to Long
        // Use longId in the method call
        // Assuming someService is a valid service, replace with actual service
        // someService.someMethod(longId);
    }
} 