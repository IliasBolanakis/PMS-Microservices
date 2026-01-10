package com.iliasbolan.taskservice.controller;

import com.iliasbolan.taskservice.entity.Task;
import com.iliasbolan.taskservice.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing Tasks.
 * <p>
 * Exposes endpoints for the entire lifecycle of a task: creation,
 * assignment, status updates, commenting, and file attachments.
 * Configured with CORS to allow access from the React frontend.
 * </p>
 */
@RestController
@RequestMapping("/api/tasks")
@CrossOrigin(origins = "http://localhost:3000")
public class TaskController {

    @Autowired
    private TaskService taskService;

    /**
     * Creates a new task in the system.
     * <p>
     * The task status and priority will be set to defaults (TO_DO, MEDIUM)
     * if not provided. The creator (Author) and Assignee are also set here.
     * </p>
     *
     * @param task The task object containing title, description, deadlines, etc.
     * @return The saved Task object with its generated ID.
     */
    @PostMapping
    public Task createTask(@RequestBody Task task) {
        return taskService.createTask(task);
    }

    /**
     * Retrieves a list of tasks filtered by Team ID.
     * Usage: GET /api/tasks?teamId=123
     *
     * @param teamId The unique identifier of the team.
     * @return A list of tasks belonging to that team.
     */
    @GetMapping
    public List<Task> getTasks(@RequestParam String teamId) {
        return taskService.getTasksByTeam(teamId);
    }

    /**
     * Updates the status of a specific task.
     * <p>
     * This endpoint accepts a partial JSON update (e.g., {"status": "DONE"}).
     * It manually parses the status string to the strict {@link Task.TaskStatus} Enum
     * to ensure data integrity.
     * </p>
     * <p>
     * Supports both PUT and PATCH to be compatible with various frontend implementations.
     * </p>
     *
     * @param id The ID of the task to update.
     * @param updateMap A map containing the key "status" and the new status value.
     * @return The updated Task object.
     * @throws RuntimeException if the status string is invalid.
     */
    @RequestMapping(value = "/{id}", method = {RequestMethod.PUT, RequestMethod.PATCH})
    public Task updateTask(@PathVariable String id, @RequestBody Map<String, String> updateMap) {
        String statusStr = updateMap.get("status");

        if (statusStr != null) {
            try {
                // Safe String -> Enum conversion
                Task.TaskStatus newStatus = Task.TaskStatus.valueOf(statusStr);
                return taskService.updateTaskStatus(id, newStatus);
            } catch (IllegalArgumentException e) {
                throw new RuntimeException("Invalid Status value: " + statusStr + ". Allowed: TO_DO, IN_PROGRESS, DONE");
            }
        }
        // Fallback: return existing task if no status provided
        throw new RuntimeException("No status provided for update");
    }

    /**
     * Adds a text comment to a specific task.
     * <p>
     * Triggers a real-time notification to the Task Author and Assignee.
     * </p>
     * Endpoint: POST /api/tasks/{taskId}/comments
     *
     * @param taskId  The ID of the task.
     * @param comment The comment object containing "author" and "text".
     * @return The updated Task object with the new comment appended.
     */
    @PostMapping("/{taskId}/comments")
    public Task addComment(@PathVariable String taskId, @RequestBody Task.Comment comment) {
        return taskService.addComment(taskId, comment);
    }

    /**
     * Uploads a file attachment to a task.
     * <p>
     * <strong>Permissions:</strong> Restricted to the assigned user only.
     * Triggers a notification to the rest of the team context (Leader/Author).
     * </p>
     *
     * @param taskId   The ID of the task to attach the file to.
     * @param file     The multipart file data.
     * @param username The username of the uploader (used for permission checks).
     * @return The updated Task object containing the new attachment metadata.
     * @throws RuntimeException If the upload fails or permission is denied.
     */
    @PostMapping("/{taskId}/attachments")
    public Task uploadAttachment(
            @PathVariable String taskId,
            @RequestParam("file") MultipartFile file,
            @RequestParam("username") String username) {
        try {
            return taskService.addAttachment(taskId, file, username);
        } catch (IOException e) {
            throw new RuntimeException("Failed to upload file");
        }
    }

    /**
     * Retrieves tasks specifically assigned to a user.
     * <p>
     * Used for the "My Tasks" personal dashboard view.
     * </p>
     * Usage: GET /api/tasks/assigned?username=john
     *
     * @param username The username of the assignee.
     * @return A list of tasks assigned to that user.
     */
    @GetMapping("/assigned")
    public List<Task> getAssignedTasks(@RequestParam String username) {
        return taskService.getTasksAssignedTo(username);
    }

    /**
     * Retrieves task statistics for a specific team to power dashboard visualizations.
     * Returns the count of tasks broken down by status.
     *
     * @param teamId The ID of the team.
     * @return A ResponseEntity containing a Map of status counts (e.g., {"TO_DO": 5, "DONE": 2}).
     */
    @GetMapping("/stats/{teamId}")
    public ResponseEntity<Map<String, Long>> getTeamStats(@PathVariable String teamId) {
        Map<String, Long> stats = taskService.getTaskStatistics(teamId);
        return ResponseEntity.ok(stats);
    }
}