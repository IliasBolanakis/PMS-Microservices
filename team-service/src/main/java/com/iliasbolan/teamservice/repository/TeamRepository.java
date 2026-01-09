package com.iliasbolan.teamservice.repository;

import com.iliasbolan.teamservice.entity.Team;
import org.springframework.data.mongodb.repository.MongoRepository;
import java.util.List;

/**
 * Repository interface for Team entity operations in MongoDB.
 */
public interface TeamRepository extends MongoRepository<Team, String> {

    /**
     * Finds all teams where the 'members' list contains the specific username.
     * Spring Data MongoDB automatically implements this based on the method name.
     *
     * @param username The username to search for within the members list.
     * @return A list of teams the user belongs to.
     */
    List<Team> findByMembersContaining(String username);
}