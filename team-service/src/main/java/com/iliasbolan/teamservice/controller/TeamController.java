package com.iliasbolan.teamservice.controller;

import com.iliasbolan.teamservice.entity.Team;
import com.iliasbolan.teamservice.service.TeamService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for managing Teams.
 * Delegates all business logic to TeamService.
 */
@RestController
@RequestMapping("/api/teams")
@CrossOrigin(origins = "http://localhost:3000")
public class TeamController {

    @Autowired
    private TeamService teamService;

    /**
     * Endpoint to create a new team.
     *
     * @param team The team data.
     * @return The created team.
     */
    @PostMapping
    public Team createTeam(@RequestBody Team team) {
        return teamService.createTeam(team);
    }

    /**
     * Endpoint to retrieve teams.
     * The logic for "All vs My Teams" is now handled entirely by the Service.
     *
     * @param username (Optional) The username to filter by.
     * @return List of teams.
     */
    @GetMapping
    public List<Team> getTeams(@RequestParam(required = false) String username) {
        return teamService.retrieveTeams(username);
    }

    /**
     * Endpoint to get a single team by ID.
     *
     * @param id The team ID.
     * @return The team object.
     */
    @GetMapping("/{id}")
    public Team getTeam(@PathVariable String id) {
        return teamService.getTeamById(id);
    }

    /**
     * Endpoint to add a member to a team.
     *
     * @param id The team ID.
     * @param body JSON body containing {"username": "..."}
     * @return The updated team.
     */
    @PostMapping("/{id}/members")
    public Team addMember(@PathVariable String id, @RequestBody Map<String, String> body) {
        // Simple extraction of data, logic is in service
        return teamService.addMember(id, body.get("username"));
    }

    /**
     * Endpoint to permanently delete a team.
     *
     * @param id The ID of the team to delete.
     */
    @DeleteMapping("/{id}")
    public void deleteTeam(@PathVariable String id) {
        teamService.deleteTeam(id);
    }
}