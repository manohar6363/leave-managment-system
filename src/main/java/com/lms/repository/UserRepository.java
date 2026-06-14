package com.lms.repository;

// =============================================
// UserRepository.java
// Spring Data JPA repository for User entity.
// Provides CRUD operations and custom queries for User.
// =============================================

import com.lms.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // Find user by username (used for Spring Security authentication)
    Optional<User> findByUsername(String username);

    // Find user by email
    Optional<User> findByEmail(String email);

    // Check if username already exists (for registration validation)
    boolean existsByUsername(String username);

    // Check if email already exists (for registration validation)
    boolean existsByEmail(String email);
}
