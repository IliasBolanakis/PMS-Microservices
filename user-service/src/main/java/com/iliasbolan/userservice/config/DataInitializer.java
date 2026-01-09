package com.iliasbolan.userservice.config;

import com.iliasbolan.userservice.entity.User;
import com.iliasbolan.userservice.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Component responsible for seeding initial data into the database on application startup.
 * <p>
 * This class implements {@link CommandLineRunner}, which means the {@link #run(String...)}
 * method is executed automatically after the Spring Boot application context is loaded.
 * </p>
 * <p>
 * Its primary purpose is to solve the "Bootstrapping Problem": ensuring a "Super Admin"
 * exists when the database is fresh/wiped, so that someone can log in and approve other users.
 * </p>
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    /**
     * Execution logic run at startup.
     * <p>
     * Logic flow:
     * 1. Checks if the 'users' table is completely empty using {@code count()}.
     * 2. If empty, creates a default Admin user.
     * 3. Sets the Admin as {@code active = true} (bypassing the need for approval).
     * 4. Hashes the default password using {@link BCryptPasswordEncoder}.
     * 5. Saves the user to the database.
     * </p>
     *
     * @param args Command line arguments (unused).
     * @throws Exception If any error occurs during database access.
     */
    @Override
    public void run(String... args) throws Exception {
        // Check if database is empty to avoid creating duplicates on restarts
        if (userRepository.count() == 0) {
            System.out.println("Database is empty. Initializing Super Admin account...");

            User admin = new User();
            admin.setUsername("admin");
            admin.setEmail("admin@system.com");
            admin.setFirstName("Super");
            admin.setLastName("Admin");

            // Critical: Set Role to ADMIN
            admin.setRole("ADMIN");

            // Critical: Set Active to TRUE so they can login immediately
            admin.setActive(true);

            // Security: Hash the default password ("admin123")
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            admin.setPassword(encoder.encode("admin123"));

            userRepository.save(admin);

            System.out.println("Super Admin created successfully.");
            System.out.println("Login with: Username='admin', Password='admin123'");
        } else {
            System.out.println("Database already contains users. Skipping initialization.");
        }
    }
}