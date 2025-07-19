package com.ams.dao;

import com.ams.model.User;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserDAO {
    // Basic CRUD Operations
    User save(User user);

    Optional<User> findById(Long id);

    List<User> findAll();

    void delete(User user);

    void deleteById(Long id);

    // Authentication related
    Optional<User> findByUsername(String username);

    Optional<User> findByEmail(String email);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);

    // Role based queries
    List<User> findByRole(String role);

    List<User> findByRoleAndStatus(String role, String status);

    // Custom queries
    List<User> findByDepartment(String department);

    List<User> findByNameContaining(String name);

    List<User> findActiveUsers();

    List<User> findInactiveUsers();

    // Batch operations
    void saveAll(List<User> users);

    // Statistics
    long countByRole(String role);

    long countActiveUsers();
}