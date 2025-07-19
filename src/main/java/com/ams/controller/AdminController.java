package com.ams.controller;

import com.ams.model.User;
import com.ams.service.UserService;
import com.ams.service.NotificationService;
import com.ams.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/users")
    public String listUsers(Model model) {
        model.addAttribute("users", userService.getAllUsers());
        return "admin/users";
    }

    @GetMapping("/users/{id}")
    public String viewUser(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        if (user == null) {
            return "redirect:/admin/users";
        }
        model.addAttribute("user", user);
        model.addAttribute("notifications", notificationService.getUserNotifications(user));
        return "admin/user-details";
    }

    @GetMapping("/users/new")
    public String showCreateUserForm(Model model) {
        model.addAttribute("user", new User());
        return "admin/user-form";
    }

    @PostMapping("/users")
    public String createUser(@Valid @ModelAttribute User user, BindingResult result, Model model) {
        if (result.hasErrors()) {
            return "admin/user-form";
        }
        if (user.getPassword() != null && !user.getPassword().isEmpty()) {
            user.setPassword(SecurityUtil.encodePassword(user.getPassword()));
        }
        userService.save(user);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/{id}/edit")
    public String showEditUserForm(@PathVariable Long id, Model model) {
        User user = userService.findById(id).orElse(null);
        if (user == null) {
            return "redirect:/admin/users";
        }
        model.addAttribute("user", user);
        return "admin/user-form";
    }

    @PostMapping("/users/{id}")
    public String updateUser(@PathVariable Long id, @Valid @ModelAttribute User user, BindingResult result) {
        if (result.hasErrors()) {
            return "admin/user-form";
        }
        userService.findById(id).ifPresent(existingUser -> {
            if (user.getPassword() == null || user.getPassword().isEmpty()) {
                user.setPassword(existingUser.getPassword());
            } else {
                user.setPassword(SecurityUtil.encodePassword(user.getPassword()));
            }
            userService.updateUser(user);
        });
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/disable")
    public String disableUser(@PathVariable Long id) {
        userService.disableUser(id);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/enable")
    public String enableUser(@PathVariable Long id) {
        userService.enableUser(id);
        return "redirect:/admin/users";
    }

    @GetMapping("/users/{id}/notifications")
    public String viewUserNotifications(@PathVariable Long id, Model model) {
        User user = userService.getUserById(id);
        if (user == null) {
            return "redirect:/admin/users";
        }
        model.addAttribute("user", user);
        model.addAttribute("notifications", notificationService.getUserNotifications(user));
        return "admin/user-notifications";
    }

//    @PostMapping("/users/{userId}/notifications/{notificationId}/delete")
//    public String deleteNotification(@PathVariable Long userId, @PathVariable Long notificationId) {
//        User user = userService.getUserById(userId);
//        if (user != null && notificationService.getNotificationById(notificationId).getUser().equals(user)) {
//            notificationService.deleteNotification(notificationId);
//        }
//        return "redirect:/admin/users/" + userId + "/notifications";
//    }

    @GetMapping("/users/search")
    public String searchUsers(@RequestParam(required = false) String query,
                              @RequestParam(required = false) String role,
                              Model model) {
        if (query != null && role != null) {
            model.addAttribute("users", userService.findByNameContaining(query));
        } else if (query != null) {
            model.addAttribute("users", userService.findByNameContaining(query));
        } else if (role != null) {
            model.addAttribute("users", userService.findByRole(role));
        } else {
            model.addAttribute("users", userService.getAllUsers());
        }
        return "admin/users";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalUsers", userService.getAllUsers().size());
        model.addAttribute("activeUsers", userService.countActiveUsers());
        return "admin/dashboard";
    }
}