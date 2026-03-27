package com.peerskill.controller;

import com.peerskill.repository.UserRepository;
import com.peerskill.repository.UserSkillRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Returns users who can teach what the current user wants to learn.
 *
 * THE KEY QUERY (study this for interviews):
 *
 * We want users whose TEACH skills overlap with MY LEARN skills.
 * Steps:
 *   1. Subquery: find all LEARN skills that belong to the current user
 *   2. Main query: join users → user_skills WHERE type='TEACH' AND skill IN (subquery result)
 *   3. GROUP BY user to count how many skills matched (for relevance sort)
 *   4. GROUP_CONCAT aggregates all matching skill names into a comma-separated string
 *   5. ORDER BY match_count DESC → most relevant matches first
 *
 * Why GROUP BY is needed: one user may match on multiple skills. Without GROUP BY
 * we'd get one row per matching skill; with GROUP BY we collapse them into one row per user.
 */
@RestController
@RequestMapping("/api/matches")
public class MatchController {

    @PersistenceContext
    private EntityManager entityManager;

    @Autowired private UserRepository userRepository;
    @Autowired private UserSkillRepository userSkillRepository;

    @GetMapping
    public ResponseEntity<?> getMatches(Authentication auth) {
        Long currentUserId = (Long) auth.getPrincipal();

        // Native SQL for the GROUP_CONCAT and COUNT match query
        String sql = """
            SELECT DISTINCT
                u.id, u.name, u.department, u.bio, u.availability,
                COUNT(us.skill) AS match_count,
                GROUP_CONCAT(us.skill ORDER BY us.skill SEPARATOR ',') AS matching_skills
            FROM users u
            JOIN user_skills us ON us.user_id = u.id AND us.type = 'TEACH'
            WHERE u.id != :currentUserId
              AND us.skill IN (
                  SELECT skill FROM user_skills
                  WHERE user_id = :currentUserId AND type = 'LEARN'
              )
            GROUP BY u.id, u.name, u.department, u.bio, u.availability
            ORDER BY match_count DESC
            """;

        @SuppressWarnings("unchecked")
        List<Object[]> rows = entityManager.createNativeQuery(sql)
            .setParameter("currentUserId", currentUserId)
            .getResultList();

        List<Map<String, Object>> matches = new ArrayList<>();
        for (Object[] row : rows) {
            // row: [id, name, department, bio, availability, match_count, matching_skills]
            String matchingSkillsCsv = row[6] != null ? (String) row[6] : "";
            List<String> matchingSkillsList = matchingSkillsCsv.isEmpty()
                ? List.of()
                : Arrays.asList(matchingSkillsCsv.split(","));

            matches.add(Map.of(
                "id",             row[0],
                "name",           row[1] != null ? row[1] : "",
                "department",     row[2] != null ? row[2] : "",
                "bio",            row[3] != null ? row[3] : "",
                "availability",   row[4] != null ? row[4] : "BOTH",
                "matchCount",     row[5],
                "matchingSkills", matchingSkillsList
            ));
        }

        return ResponseEntity.ok(matches);
    }
}
