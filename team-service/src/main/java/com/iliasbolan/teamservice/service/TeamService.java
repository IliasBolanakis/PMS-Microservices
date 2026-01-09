package com.iliasbolan.teamservice.service;

import com.iliasbolan.teamservice.entity.Team;
import com.iliasbolan.teamservice.repository.TeamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

/**
 * Service class containing business logic for Team management.
 * Handles creation, retrieval, membership updates, and deletion.
 */
@Service
public class TeamService {

    @Autowired
    private TeamRepository teamRepository;

    /**
     * Creates a new team.
     * Sets the creation date to now.
     * Adds the leader as the first member automatically.
     *
     * @param team The Team object containing name and leader.
     * @return The saved Team object.
     */
    public Team createTeam(Team team) {
        team.setCreatedAt(java.time.LocalDateTime.now());
        // Business Logic: Leader must be a member
        if (team.getMembers() == null) {
            team.setMembers(new java.util.ArrayList<>());
        }
        if (!team.getMembers().contains(team.getLeader())) {
            team.getMembers().add(team.getLeader());
        }
        return teamRepository.save(team);
    }

    /**
     * Retrieves teams based on the user context.
     * Moves the decision logic out of the Controller.
     *
     * @param username The username of the requester. If null, implies Admin request for all data.
     * @return A list of applicable teams.
     */
    public List<Team> retrieveTeams(String username) {
        if (username == null || username.isEmpty()) {
            // Requirement: Admin sees all teams
            return teamRepository.findAll();
        } else {
            // Requirement: Members see only their own teams
            return teamRepository.findByMembersContaining(username);
        }
    }

    /**
     * Retrieves a specific team by its ID.
     *
     * @param id The ID of the team.
     * @return The Team object.
     * @throws RuntimeException if the team is not found.
     */
    public Team getTeamById(String id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Team not found"));
    }

    /**
     * Adds a new member to an existing team.
     * Contains logic to prevent duplicate members.
     *
     * @param teamId   The ID of the team.
     * @param username The username of the new member.
     * @return The updated Team object.
     */
    public Team addMember(String teamId, String username) {
        Team team = getTeamById(teamId);
        // Business Logic: Check for duplicates before adding
        if (!team.getMembers().contains(username)) {
            team.getMembers().add(username);
            return teamRepository.save(team);
        }
        return team;
    }

    /**
     * Permanently deletes a team from the database.
     *
     * @param id The ID of the team to delete.
     */
    public void deleteTeam(String id) {
        teamRepository.deleteById(id);
    }
}