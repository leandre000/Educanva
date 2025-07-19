package com.ams.service.impl;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.ams.dao.UserDAO;
import com.ams.model.User;
import com.ams.service.UserService;
import com.ams.service.EmailService;
import com.ams.util.SecurityUtil;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserDAO userDAO;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    @Autowired
    public UserServiceImpl(UserDAO userDAO, EmailService emailService, PasswordEncoder passwordEncoder) {
        this.userDAO = userDAO;
        this.emailService = emailService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public User registerUser(User user) {
        if (existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists");
        }
        if (existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists");
        }
        if (!SecurityUtil.isPasswordStrong(user.getPassword())) {
            throw new RuntimeException("Password does not meet security requirements");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setEnabled(true);
        user.setAccountNonLocked(true);

        return userDAO.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByUsername(String username) {
        return userDAO.findByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findByEmail(String email) {
        return userDAO.findByEmail(email);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, String newPassword) {
        User user = userDAO.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found with ID: " + userId));

        user.setPassword(passwordEncoder.encode(newPassword));
        userDAO.save(user);
    }

    @Override
    @Transactional
    public String generatePasswordResetToken(String email) {
        User user = userDAO.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found with email: " + email));

        String token = UUID.randomUUID().toString();
        user.setPasswordResetToken(token);
        user.setPasswordResetTokenExpiration(LocalDateTime.now().plus(1, ChronoUnit.HOURS));

        userDAO.save(user);
        return token;
    }

    @Override
    @Transactional
    public User save(User user) {
        return userDAO.save(user);
    }

    @Override
    @Transactional
    public void updatePassword(User user, String newPassword) {
        user.setPassword(passwordEncoder.encode(newPassword));
        userDAO.save(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByNameContaining(String name) {
        return userDAO.findByNameContaining(name);
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<User> findById(Long id) {
        return userDAO.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findAll() {
        return userDAO.findAll();
    }

    @Override
    @Transactional
    public void delete(User user) {
        userDAO.delete(user);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByUsername(String username) {
        return userDAO.existsByUsername(username);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean existsByEmail(String email) {
        return userDAO.existsByEmail(email);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByRole(String role) {
        return userDAO.findByRole(role);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findByDepartment(String department) {
        return userDAO.findByDepartment(department);
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> findActiveUsers() {
        return userDAO.findActiveUsers();
    }

    @Override
    @Transactional
    public void resetPassword(String email) {
        String resetToken = UUID.randomUUID().toString();
        System.out.println("Password reset token for " + email + ": " + resetToken);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verifyPasswordResetToken(String token) {
        return token != null && !token.isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userDAO.findAll();
    }

    @Override
    @Transactional
    public void updateProfile(User user) {
        User existingUser = userDAO.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!existingUser.getEmail().equals(user.getEmail()) && existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already in use");
        }

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());

        userDAO.save(existingUser);
    }


    public boolean isValidPassword(String password) {
        return SecurityUtil.isPasswordStrong(password);
    }

    @Transactional
    public void lockUserAccount(Long userId) {
        userDAO.findById(userId).ifPresent(user -> {
            user.setAccountNonLocked(false);
            userDAO.save(user);
        });
    }

    @Transactional
    public void unlockUserAccount(Long userId) {
        userDAO.findById(userId).ifPresent(user -> {
            user.setAccountNonLocked(true);
            userDAO.save(user);
        });
    }

    @Override
    @Transactional
    public void disableUser(Long userId) {
        userDAO.findById(userId).ifPresent(user -> {
            user.setEnabled(false);
            userDAO.save(user);
        });
    }

    @Override
    @Transactional(readOnly = true)
    public User getUserById(Long id) {
        return userDAO.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userDAO.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        userDAO.delete(user);
    }

    @Override
    @Transactional
    public User updateUser(User user) {
        User existingUser = userDAO.findById(user.getId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!existingUser.getEmail().equals(user.getEmail()) && existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already in use");
        }

        existingUser.setFirstName(user.getFirstName());
        existingUser.setLastName(user.getLastName());
        existingUser.setEmail(user.getEmail());

        userDAO.save(existingUser);
        return existingUser;
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verifyPassword(Long id, String password) {
        User user = userDAO.findById(id).orElseThrow(() -> new RuntimeException("User not found"));
        return passwordEncoder.matches(password, user.getPassword());
    }

    @Override
    @Transactional(readOnly = true)
    public long countActiveUsers() {
        return userDAO.countActiveUsers();
    }

    @Override
    @Transactional
    public void enableUser(Long userId) {
        userDAO.findById(userId).ifPresent(user -> {
            user.setEnabled(true);
            userDAO.save(user);
        });
    }
}
