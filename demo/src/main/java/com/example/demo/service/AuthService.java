package com.example.demo.service;

import com.example.demo.dto.RegistrationRequest;
import com.example.demo.model.User;
import com.example.demo.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    // Constructor Injection for the repository and the password encoder
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user. Performs existence check and hashes the password before saving.
     * * @param request The DTO containing the user's details (name, email, password).
     * @return The newly created User object.
     * @throws IllegalStateException if a user with the given email already exists.
     */
    public User registerNewUser(RegistrationRequest request) throws IllegalStateException {
        
        // 1. Check if a user with this email already exists (Fixing the Optional issue here)
        Optional<User> existingUser = userRepository.findByEmail(request.getEmail());
        
        if (existingUser.isPresent()) {
            throw new IllegalStateException("Email " + request.getEmail() + " is already taken.");
        }

        // 2. Create the new User entity
        User newUser = new User();
        newUser.setName(request.getName());
        newUser.setEmail(request.getEmail());
        
        // 3. HASH the password using BCrypt before saving (CRUCIAL SECURITY STEP)
        String hashedPassword = passwordEncoder.encode(request.getPassword());
        newUser.setPassword(hashedPassword);

        // 4. Save the user to the database
        return userRepository.save(newUser);
    }
    
    // NOTE: The login logic is primarily handled by Spring Security's AuthenticationManager
    // using the UserService (UserDetailsService) and PasswordEncoder. 
    // No explicit 'login' method is typically needed here.
}