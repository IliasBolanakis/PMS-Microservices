package com.iliasbolan.taskservice.entity;

import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import java.time.LocalDateTime;

/**
 * Represents a notification for a user.
 * Stored in MongoDB collection 'notifications'.
 */
@Document(collection = "notifications")
@Data
@NoArgsConstructor
public class Notification {

    @Id
    private String id;

    /**
     * The username of the person who should receive this notification.
     */
    private String recipient;

    /**
     * The notification message (e.g., "Task X is completed").
     */
    private String message;

    /**
     * When the event occurred.
     */
    private LocalDateTime timestamp;

    /**
     * Whether the user has seen this notification.
     */
    private boolean isRead = false;

    public Notification(String recipient, String message) {
        this.recipient = recipient;
        this.message = message;
        this.timestamp = LocalDateTime.now();
        this.isRead = false;
    }
}