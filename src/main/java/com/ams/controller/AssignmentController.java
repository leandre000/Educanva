package com.ams.controller;

import com.ams.dao.AssignmentDAO;
import com.ams.model.Assignment;
import com.ams.model.Submission;
import com.ams.model.User;
import com.ams.service.AssignmentService;
import com.ams.service.NotificationService;
import com.ams.util.SecurityUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.security.Principal;
import java.util.Date;

@Controller
@RequestMapping("/assignments")
public class AssignmentController {

    private final AssignmentDAO assignmentDAO;

    @Autowired
    private AssignmentService assignmentService;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    public AssignmentController(AssignmentDAO assignmentDAO) {
        this.assignmentDAO = assignmentDAO;
    }

    @GetMapping
    public String listAssignments(Model model) {
        model.addAttribute("assignments", assignmentService.getAllAssignments());
        return "assignments/list";
    }

    @GetMapping("/{id}")
    public String viewAssignment(@PathVariable Long id, Model model) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        model.addAttribute("assignment", assignment);
        return "assignments/view";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("assignment", new Assignment());
        return "assignments/form";
    }

    @PostMapping
    public String createAssignment(@Valid Assignment assignment, BindingResult result, Principal principal) {
        if (result.hasErrors()) {
            return "assignments/form";
        }

        assignment.setCreatedBy(principal.getName());
        Assignment savedAssignment = assignmentService.saveAssignment(assignment);
        notificationService.notifyNewAssignment(savedAssignment);

        return "redirect:/assignments/" + savedAssignment.getId();
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        model.addAttribute("assignment", assignment);
        return "assignments/form";
    }

    @PostMapping("/{id}")
    public String updateAssignment(@PathVariable Long id, @Valid Assignment assignment,
                                   BindingResult result, Principal principal) {
        if (result.hasErrors()) {
            return "assignments/form";
        }

        assignment.setId(id);
        assignment.setLastModifiedBy(principal.getName());
        Assignment updatedAssignment = assignmentService.updateAssignment(assignment);
        notificationService.notifyAssignmentUpdate(updatedAssignment);

        return "redirect:/assignments/" + updatedAssignment.getId();
    }

    @PostMapping("/{id}/delete")
    public String deleteAssignment(@PathVariable Long id) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        assignmentService.deleteAssignment(id);
        notificationService.notifyAssignmentCancellation(assignment);
        return "redirect:/assignments";
    }

    @GetMapping("/{id}/submit")
    public String showSubmissionForm(@PathVariable Long id, Model model) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        model.addAttribute("assignment", assignment);
        model.addAttribute("submission", new Submission());
        return "assignments/submit";
    }

    @PostMapping("/{id}/submit")
    public String submitAssignment(@PathVariable Long id,
                                   @RequestParam("file") MultipartFile file,
                                   Principal principal) {
        User student = getCurrentUser(principal);
        Assignment assignment = assignmentService.getAssignmentById(id);

        Submission submission = assignmentService.submitAssignment(assignment, student, file);
        notificationService.notifyTeacherNewSubmission(submission);

        return "redirect:/assignments/" + id;
    }

    @GetMapping("/{id}/submissions")
    public String viewSubmissions(@PathVariable Long id, Model model) {
        Assignment assignment = assignmentService.getAssignmentById(id);
        model.addAttribute("assignment", assignment);
        model.addAttribute("submissions", assignment.getSubmissions());
        return "assignments/submissions";
    }

    @GetMapping("/search")
    public String searchAssignments(@RequestParam String query, Model model) {
        model.addAttribute("assignments", assignmentDAO.findByTitleContaining(query));
        return "assignments/list";
    }

    @GetMapping("/course/{courseId}")
    public String getAssignmentsByCourse(@PathVariable Long courseId, Model model) {
        model.addAttribute("assignments", assignmentDAO.findByCourseId(courseId));
        return "assignments/list";
    }

    @GetMapping("/due-soon")
    public String getDueSoonAssignments(Model model) {
        Date now = new Date();
        model.addAttribute("assignments", assignmentDAO.findByDueDateAfter(now));
        return "assignments/list";
    }

    @GetMapping("/overdue")
    public String getOverdueAssignments(Model model) {
        Date now = new Date();
        model.addAttribute("assignments", assignmentDAO.findByDueDateBefore(now));
        return "assignments/list";
    }

    @GetMapping("/statistics")
    public String getAssignmentStatistics(@RequestParam Long courseId, Model model) {
        model.addAttribute("totalAssignments", assignmentDAO.countByCourseId(courseId));
        model.addAttribute("averageScore", assignmentDAO.getAverageScoreByCourseId(courseId));
        model.addAttribute("submittedCount", assignmentDAO.countSubmittedAssignmentsByCourseId(courseId));
        return "assignments/statistics";
    }

    private User getCurrentUser(Principal principal) {
        // Implementation to get current user
        return null; // Replace with actual implementation
    }
}
