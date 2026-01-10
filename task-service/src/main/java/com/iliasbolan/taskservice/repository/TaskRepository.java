package com.iliasbolan.taskservice.repository;

import com.iliasbolan.taskservice.entity.Task;
import com.iliasbolan.taskservice.entity.Task.TaskStatus;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/**
 * Repository interface for Task entity operations in MongoDB.
 * Extends MongoRepository to provide standard CRUD operations.
 */
public interface TaskRepository extends MongoRepository<Task, String> {

    /**
     * Finds all tasks belonging to a specific team.
     *
     * @param teamId The ID of the team.
     * @return A list of tasks for that team.
     */
    List<Task> findByTeamId(String teamId);

    /**
     * Finds all tasks assigned to a specific user.
     *
     * @param username The username of the assignee.
     * @return A list of tasks assigned to this user.
     */
    List<Task> findByAssignedTo(String username);

    /**
     * Counts the number of tasks associated with a specific team and status.
     * Used to generate statistics for the dashboard pie chart.
     *
     * @param teamId The unique identifier of the team.
     * @param status The status of the tasks to count (TO_DO, IN_PROGRESS, DONE).
     * @return The count of tasks matching the criteria.
     */
    long countByTeamIdAndStatus(String teamId, TaskStatus status);

}