package com.iliasbolan.taskservice.service;

import com.iliasbolan.taskservice.entity.Notification;
import com.iliasbolan.taskservice.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.io.IOException;

/**
 * Service responsible for managing real-time notification delivery via Server-Sent Events (SSE).
 * <p>
 * This service maintains active HTTP connections with clients and pushes data to them asynchronously.
 * It fulfills the optional requirement for asynchronous updates without page refresh.
 * </p>
 */
@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    /**
     * A thread-safe map to store active SseEmitters for each user.
     * Key: Username, Value: SseEmitter object representing the live connection.
     */
    private final Map<String, SseEmitter> emitters = new ConcurrentHashMap<>();

    /**
     * Subscribes a user to the real-time notification stream.
     * <p>
     * This method creates a long-lived HTTP connection (SSE). When the server has data,
     * it pushes it through this emitter. The connection is kept open for 1 hour.
     * </p>
     *
     * @param username The username of the client subscribing to the stream.
     * @return An {@link SseEmitter} instance that holds the connection.
     */
    public SseEmitter subscribe(String username) {
        // Timeout set to 1 hour (3600000 ms). After this, the client must reconnect.
        SseEmitter emitter = new SseEmitter(3600000L);

        emitters.put(username, emitter);

        // Cleanup logic to prevent memory leaks when connections close
        emitter.onCompletion(() -> emitters.remove(username));
        emitter.onTimeout(() -> emitters.remove(username));
        emitter.onError((e) -> emitters.remove(username));

        return emitter;
    }

    /**
     * Sends a notification to a specific user.
     * <p>
     * This method performs two actions:
     * 1. <strong>Synchronous:</strong> Saves the notification to MongoDB so it appears in the user's history.
     * 2. <strong>Asynchronous:</strong> If the user is currently online (subscribed), pushes the notification instantly.
     * </p>
     *
     * @param recipient The username of the receiver.
     * @param message   The text content of the notification.
     */
    public void sendNotification(String recipient, String message) {
        // 1. Persistence: Save to Database
        Notification note = new Notification(recipient, message);
        Notification savedNote = notificationRepository.save(note);

        // 2. Real-Time: Push to Browser
        SseEmitter emitter = emitters.get(recipient);
        if (emitter != null) {
            try {
                // Send the event named "notification" containing the JSON data
                emitter.send(SseEmitter.event()
                        .name("notification")
                        .data(savedNote));
            } catch (IOException e) {
                // If pushing fails, assume client disconnected and remove emitter
                emitters.remove(recipient);
            }
        }
    }
}