package com.ams.service;

import com.ams.model.User;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

public interface UserService {
    // User Management
    List<User> getAllUsers();
    List<User> findAll();
    User getUserById(Long id);
    Optional<User> findById(Long id);
    User save(User user);
    void delete(User user);
    void deleteUser(Long id);
    User updateUser(User user);
    
    // Registration and Authentication
    User registerUser(User user);
    boolean verifyPassword(Long userId, String password);
    
    // User Status Management
    void enableUser(Long id);
    void disableUser(Long id);
    long countActiveUsers();

    
    // Search and Query Operations
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    List<User> findByNameContaining(String query);
    List<User> findByRole(String role);
    List<User> findActiveUsers();
    List<User> findByDepartment(String department);
    
    // Existence Checks
    boolean existsByEmail(String email);
    boolean existsByUsername(String username);
    
    // Profile and Password Management
    void updateProfile(User user);
    void updatePassword(User user, String newPassword);
    void changePassword(Long userId, String newPassword);
    void resetPassword(String email);
    boolean verifyPasswordResetToken(String token);
    String generatePasswordResetToken(String email);
} 