package com.iliasbolan.userservice.repository;


import com.iliasbolan.userservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

/**
 * Repository interface for User entity operations.
 * Extends JpaRepository to provide standard CRUD methods without boilerplate code.
 */
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Finds a user by their unique username.
     * @param username The username to search for.
     * @return An Optional containing the User if found.
     */
    Optional<User> findByUsername(String username);

    /**
     * Finds a user by their email address.
     * @param email The email to search for.
     * @return An Optional containing the User if found.
     */
    Optional<User> findByEmail(String email);

    /**
     * Checks if a username is registered.
     * @param username The username to search.
     * @return The boolean response.
     */
    boolean existsUserByUsername(String username);

}