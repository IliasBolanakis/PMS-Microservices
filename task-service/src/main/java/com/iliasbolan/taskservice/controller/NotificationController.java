package com.iliasbolan.taskservice.controller;

import com.iliasbolan.taskservice.entity.Notification;
import com.iliasbolan.taskservice.repository.NotificationRepository;
import com.iliasbolan.taskservice.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.List;

/**
 * Controller for managing User Notifications.
 * Supports both standard retrieval (GET) and real-time streaming (SSE).
 */
@RestController
@RequestMapping("/api/notifications")
@CrossOrigin(origins = "http://localhost:3000")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * Retrieves the history of notifications for a user.
     * Used to populate the list on page load.
     *
     * @param username The username to fetch notifications for.
     * @return List of past notifications.
     */
    @GetMapping
    public List<Notification> getNotifications(@RequestParam String username) {
        return notificationRepository.findByRecipientOrderByTimestampDesc(username);
    }

    /**
     * Establishes a real-time Server-Sent Events (SSE) stream.
     * The client (browser) keeps this connection open to receive updates.
     *
     * @param username The username subscribing to the stream.
     * @return An SseEmitter handling the live connection.
     */
    @GetMapping("/stream")
    public SseEmitter streamNotifications(@RequestParam String username) {
        return notificationService.subscribe(username);
    }

    /**
     * Marks a notification as read.
     *
     * @param id The ID of the notification.
     */
    @PutMapping("/{id}/read")
    public void markAsRead(@PathVariable String id) {
        notificationRepository.findById(id).ifPresent(n -> {
            n.setRead(true);
            notificationRepository.save(n);
        });
    }
}