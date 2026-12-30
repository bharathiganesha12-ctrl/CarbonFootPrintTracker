package com.example.demo.repository;

import com.example.demo.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional; // <-- REQUIRED IMPORT

public interface UserRepository extends JpaRepository<User, Long> {
    
    // 1. Method to find a user by their unique email (used for login and registration check)
    Optional<User> findByEmail(String email);
    
    // You may also need a method to find by the user's primary key (e.g., userId)
    // Optional<User> findByUserId(Long userId);
}