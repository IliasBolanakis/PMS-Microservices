package com.iliasbolan.taskservice.service;

import com.iliasbolan.taskservice.entity.Task;
import com.iliasbolan.taskservice.entity.Task.TaskStatus;
import com.iliasbolan.taskservice.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.Map;

/**
 * Service class containing business logic for Task management.
 */
@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private NotificationService notificationService;

    /**
     * Creates a new task and notifies the assignee.
     *
     * @param task The task entity to create.
     * @return The persisted Task object.
     */
    public Task createTask(Task task) {
        // Set Default Status if null
        if (task.getStatus() == null) {
            task.setStatus(Task.TaskStatus.TO_DO);
        }

        // Set Default Priority if null
        if (task.getPriority() == null) {
            task.setPriority(Task.TaskPriority.MEDIUM);
        }

        task.setCreatedAt(java.time.LocalDateTime.now());

        // Default assignee is author if not provided
        if (task.getAssignedTo() == null || task.getAssignedTo().isEmpty()) {
            task.setAssignedTo(task.getAuthor());
        }

        Task savedTask = taskRepository.save(task);

        // Notification: Notify Assignee if different from Author
        if (!savedTask.getAssignedTo().equals(savedTask.getAuthor())) {
            notificationService.sendNotification(savedTask.getAssignedTo(),
                    "🆕 Assigned to you: " + savedTask.getTitle());
        }
        return savedTask;
    }

    /**
     * Updates a task's status and notifies the author.
     * <p>
     * Now accepts the strict {@link Task.TaskStatus} Enum.
     * </p>
     *
     * @param taskId The ID of the task.
     * @param status The new status Enum.
     * @return The updated Task object.
     */
    public Task updateTaskStatus(String taskId, Task.TaskStatus status) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        task.setStatus(status);
        Task updatedTask = taskRepository.save(task);

        // Notify Author about progress
        notificationService.sendNotification(task.getAuthor(),
                "📢 Task '" + task.getTitle() + "' is now " + status);

        return updatedTask;
    }

    /**
     * Retrieves all tasks associated with a specific team ID.
     *
     * @param teamId The ID of the team.
     * @return A list of tasks found.
     */
    public List<Task> getTasksByTeam(String teamId) {
        return taskRepository.findByTeamId(teamId);
    }

    /**
     * Adds a comment to a task and notifies relevant users.
     * <p>
     * <strong>Notification Logic:</strong>
     * 1. If the commenter is NOT the Assignee, notify the Assignee.
     * 2. If the commenter is NOT the Author, notify the Author.
     * This ensures team members involved in the task stay updated in real-time.
     * </p>
     *
     * @param taskId  The ID of the task to comment on.
     * @param comment The comment object containing text and author.
     * @return The updated Task.
     */
    public Task addComment(String taskId, Task.Comment comment) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        if (task.getComments() == null) {
            task.setComments(new java.util.ArrayList<>());
        }

        // Set timestamp if missing
        if (comment.getTimestamp() == null) {
            comment.setTimestamp(java.time.LocalDateTime.now());
        }

        task.getComments().add(comment);
        Task savedTask = taskRepository.save(task);

        // --- REAL-TIME NOTIFICATION LOGIC ---
        String commenter = comment.getAuthor();
        String notificationMsg = "💬 " + commenter + " commented on '" + task.getTitle() + "'";

        // 1. Notify Assignee (if they didn't write the comment)
        if (task.getAssignedTo() != null && !task.getAssignedTo().equals(commenter)) {
            notificationService.sendNotification(task.getAssignedTo(), notificationMsg);
        }

        // 2. Notify Task Author (if they didn't write the comment AND aren't the assignee)
        // (Prevent duplicate notification if Author == Assignee)
        if (task.getAuthor() != null
                && !task.getAuthor().equals(commenter)
                && !task.getAuthor().equals(task.getAssignedTo())) {
            notificationService.sendNotification(task.getAuthor(), notificationMsg);
        }

        return savedTask;
    }
    /**
     * Retrieves tasks assigned to a specific user.
     *
     * @param username The username of the assignee.
     * @return List of tasks.
     */
    public List<Task> getTasksAssignedTo(String username) {
        return taskRepository.findByAssignedTo(username);
    }

    /**
     * Adds a binary file attachment to a specific task.
     * <p>
     * <strong>Security Check:</strong> Only the user assigned to the task is allowed
     * to upload files. Any other user (even the leader) will be rejected.
     * </p>
     *
     * @param taskId           The unique ID of the task.
     * @param file             The file uploaded via multipart form data.
     * @param uploaderUsername The username of the person performing the upload.
     * @return The updated Task object containing the new attachment.
     * @throws IOException If the file cannot be read.
     * @throws RuntimeException If the task ID is invalid or the user is not authorized.
     */
    public Task addAttachment(String taskId, MultipartFile file, String uploaderUsername) throws IOException {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new RuntimeException("Task not found"));

        // PERMISSION CHECK: Only the Assignee can upload
        // Requirement: "Uploads by the person assigned the task"
        if (!task.getAssignedTo().equals(uploaderUsername)) {
            throw new RuntimeException("Permission Denied: Only the assigned user can upload files.");
        }

        if (task.getAttachments() == null) {
            task.setAttachments(new java.util.ArrayList<>());
        }

        // Create the attachment object
        Task.Attachment attachment = new Task.Attachment(
                file.getOriginalFilename(),
                file.getContentType(),
                file.getBytes(),
                uploaderUsername
        );

        task.getAttachments().add(attachment);
        Task savedTask = taskRepository.save(task);

        // NOTIFICATION LOGIC
        // Notify the Author (if they are different from the assignee/uploader)
        if (!task.getAuthor().equals(uploaderUsername)) {
            notificationService.sendNotification(task.getAuthor(),
                    "📎 " + uploaderUsername + " attached a file to task '" + task.getTitle() + "'");
        }

        return savedTask;
    }

    /**
     * Aggregates task statistics for a specific team.
     * Queries the database for the count of tasks in each lifecycle state
     * (TO_DO, IN_PROGRESS, DONE) to populate visual charts.
     *
     * @param teamId The ID of the team to generate statistics for.
     * @return A Map containing the status name as the key and the task count as the value.
     */
    public Map<String, Long> getTaskStatistics(String teamId) {
        Map<String, Long> stats = new HashMap<>();

        // Fetch counts for each enum constant
        stats.put("TO_DO", taskRepository.countByTeamIdAndStatus(teamId, TaskStatus.TO_DO));
        stats.put("IN_PROGRESS", taskRepository.countByTeamIdAndStatus(teamId, TaskStatus.IN_PROGRESS));
        stats.put("DONE", taskRepository.countByTeamIdAndStatus(teamId, TaskStatus.DONE));

        return stats;
    }
}