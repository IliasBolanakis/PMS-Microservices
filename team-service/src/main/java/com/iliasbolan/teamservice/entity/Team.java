package com.iliasbolan.teamservice.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a Team of users.
 * Stored in MongoDB.
 */
@Document(collection = "teams")
@Data
@NoArgsConstructor
public class Team {

    @Id
    private String id;

    private String name;
    private String description;

    /**
     * The username of the Team Leader who owns this team.
     */
    private String leader;

    /**
     * List of usernames belonging to this team.
     * Includes the leader and regular members.
     */
    private List<String> members = new ArrayList<>();

    private LocalDateTime createdAt = LocalDateTime.now();
}