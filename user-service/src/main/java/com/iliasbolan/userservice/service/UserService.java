package com.iliasbolan.userservice.service;

import com.iliasbolan.userservice.entity.User;
import com.iliasbolan.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder; // Import BCrypt
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Service class for User Management.
 * Includes business logic for Registration (with Hashing), Login (with Verification),
 * and Admin actions (Activation).
 */
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    // Initialize the password encoder
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    /**
     * Registers a new user.
     * Business Logic:
     * 1. Checks if username already exists.
     * 2. Sets 'active' to false (Admin approval required).
     * 3. Sets default role to MEMBER if not specified.
     * 4. [NEW] Hashes the password securely before saving.
     *
     * @param user The user data provided during sign-up.
     * @return The saved User object.
     * @throws RuntimeException if username exists.
     */
    public User registerUser(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        // Account needs Admin approval
        user.setActive(false);

        if (user.getRole() == null || user.getRole().isEmpty()) {
            user.setRole("MEMBER");
        }

        // Hash the password
        String encodedPassword = passwordEncoder.encode(user.getPassword());
        user.setPassword(encodedPassword);

        return userRepository.save(user);
    }

    /**
     * Authenticates a user.
     * Business Logic:
     * 1. Finds user by username.
     * 2. [NEW] Verifies the raw password against the stored hash.
     * 3. Checks if account is ACTIVE. Only active users can log in.
     *
     * @param username The input username.
     * @param rawPassword The input password (plain text).
     * @return The User object if authentication is successful.
     * @throws RuntimeException if auth fails or user is inactive.
     */
    public User login(String username, String rawPassword) {
        Optional<User> userOpt = userRepository.findByUsername(username);

        if (userOpt.isPresent()) {
            User user = userOpt.get();

            // Use matches() to verify hash
            if (passwordEncoder.matches(rawPassword, user.getPassword())) {

                // Check Active Status
                if (!user.isActive()) {
                    throw new RuntimeException("Account is pending approval.");
                }
                return user; // Login Success
            }
        }
        throw new RuntimeException("Invalid credentials");
    }

    /**
     * Retrieves all users.
     *
     * @return List of all users.
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Activates a pending user account (Admin Action).
     * Requirement: Admins can activate users.
     *
     * @param userId The ID of the user to activate.
     * @return The updated User object.
     */
    public User activateUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setActive(true);
        return userRepository.save(user);
    }
}