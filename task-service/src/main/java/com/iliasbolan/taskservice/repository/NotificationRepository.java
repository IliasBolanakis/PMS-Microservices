package com.iliasbolan.taskservice.repository;

import com.iliasbolan.taskservice.entity.Notification;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/**
 * Repository interface for Notification entity operations in MongoDB.
 * Extends MongoRepository to provide standard CRUD operations.
 */
public interface NotificationRepository extends MongoRepository<Notification, String> {

    /**
     * Finds all notifications for a specific user, sorted by newest first.
     */
    List<Notification> findByRecipientOrderByTimestampDesc(String recipient);
}