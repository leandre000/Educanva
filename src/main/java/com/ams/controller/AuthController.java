package com.ams.controller;

import com.ams.model.User;
import com.ams.service.UserService;
import com.ams.util.SecurityUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    @Autowired
    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String showLoginForm() {
        if (SecurityUtil.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        if (SecurityUtil.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@ModelAttribute User user, RedirectAttributes redirectAttributes) {
        try {
            userService.registerUser(user);
            redirectAttributes.addFlashAttribute("success", "Registration successful! Please login.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/register";
        }
    }

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {
        if (SecurityUtil.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam String email, RedirectAttributes redirectAttributes) {
        try {
            userService.resetPassword(email);
            redirectAttributes.addFlashAttribute("success", "Password reset instructions have been sent to your email.");
            return "redirect:/auth/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error processing password reset request.");
            return "redirect:/auth/forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String showResetPasswordForm(@RequestParam String token, Model model) {
        if (!userService.verifyPasswordResetToken(token)) {
            return "redirect:/auth/forgot-password?error=invalid";
        }
        model.addAttribute("token", token);
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String processPasswordReset(@RequestParam String token, 
                                     @RequestParam String password,
                                     RedirectAttributes redirectAttributes) {
        try {
            Long userId = Long.parseLong(token);
            userService.changePassword(userId, password);
            redirectAttributes.addFlashAttribute("success", "Password has been reset successfully!");
            return "redirect:/auth/login";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/reset-password?token=" + token;
        }
    }

    @GetMapping("/change-password")
    public String showChangePasswordForm() {
        return "auth/change-password";
    }

    @PostMapping("/change-password")
    public String processChangePassword(@RequestParam String oldPassword,
                                      @RequestParam String newPassword,
                                      RedirectAttributes redirectAttributes) {
        try {
            String username = SecurityUtil.getCurrentUsername();
            if (username == null) {
                return "redirect:/auth/login";
            }
            
            userService.findByUsername(username).ifPresent(user -> {
                Long userId = user.getId().longValue();
                if (!userService.verifyPassword(userId, oldPassword)) {
                    throw new RuntimeException("Current password is incorrect");
                }
                userService.updatePassword(user, newPassword);
            });
            
            redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
            return "redirect:/dashboard";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/change-password";
        }
    }

    @GetMapping("/logout-success")
    public String logoutSuccess(RedirectAttributes redirectAttributes) {
        redirectAttributes.addFlashAttribute("success", "You have been logged out successfully.");
        return "redirect:/auth/login";
    }
} 