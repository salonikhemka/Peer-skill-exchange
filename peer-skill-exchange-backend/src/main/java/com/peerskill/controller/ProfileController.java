package com.peerskill.controller;

import com.peerskill.entity.User;
import com.peerskill.entity.UserSkill;
import com.peerskill.repository.UserRepository;
import com.peerskill.repository.UserSkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handles profile viewing and editing.
 * All endpoints require a valid JWT (enforced by SecurityConfig + JwtAuthFilter).
 *
 * The current user's ID is extracted from the JWT via the Authentication object
 * (SecurityContextHolder → JwtAuthFilter set the principal = userId).
 */
@RestController
@RequestMapping("/api/profile")
public class ProfileController {

    @Autowired private UserRepository userRepository;
    @Autowired private UserSkillRepository userSkillRepository;

    /** Helper: get the Long userId from the Spring Security authentication principal */
    private Long currentUserId(Authentication auth) {
        return (Long) auth.getPrincipal();
    }

    /**
     * GET /api/profile/me
     * Returns the current user's profile data + their skills split by type.
     */
    @GetMapping("/me")
    public ResponseEntity<?> getProfile(Authentication auth) {
        Long userId = currentUserId(auth);

        return userRepository.findById(userId).map(user -> {
            List<UserSkill> skills = userSkillRepository.findByUserId(userId);

            // Split into teach and learn lists for easy frontend use
            List<String> teachSkills = skills.stream()
                .filter(s -> "TEACH".equals(s.getType()))
                .map(UserSkill::getSkill)
                .collect(Collectors.toList());

            List<String> learnSkills = skills.stream()
                .filter(s -> "LEARN".equals(s.getType()))
                .map(UserSkill::getSkill)
                .collect(Collectors.toList());

            return ResponseEntity.ok(Map.of(
                "id",           user.getId(),
                "name",         user.getName(),
                "email",        user.getEmail(),
                "department",   user.getDepartment() != null ? user.getDepartment() : "",
                "bio",          user.getBio() != null ? user.getBio() : "",
                "availability", user.getAvailability(),
                "teachSkills",  teachSkills,
                "learnSkills",  learnSkills
            ));
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * PUT /api/profile/me
     * Update bio, department, and/or availability — partial updates supported.
     */
    @PutMapping("/me")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, String> body,
                                           Authentication auth) {
        Long userId = currentUserId(auth);

        return userRepository.findById(userId).map(user -> {
            if (body.containsKey("bio"))          user.setBio(body.get("bio"));
            if (body.containsKey("department"))   user.setDepartment(body.get("department"));
            if (body.containsKey("availability")) user.setAvailability(body.get("availability"));
            userRepository.save(user);
            return ResponseEntity.ok(Map.of("message", "Profile updated"));
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/profile/skills
     * Replace ALL skills for the current user.
     * Strategy: delete existing rows, insert new ones.
     * Input: { "teachSkills": ["Python","Java"], "learnSkills": ["Figma"] }
     */
    @PostMapping("/skills")
    @Transactional
    public ResponseEntity<?> saveSkills(@RequestBody Map<String, List<String>> body,
                                        Authentication auth) {
        Long userId = currentUserId(auth);

        // Delete all existing skills for this user
        userSkillRepository.deleteByUserId(userId);

        List<UserSkill> newSkills = new ArrayList<>();

        List<String> teachSkills = body.getOrDefault("teachSkills", List.of());
        for (String skill : teachSkills) {
            if (!skill.isBlank()) {
                UserSkill us = new UserSkill();
                us.setUserId(userId);
                us.setSkill(skill.trim());
                us.setType("TEACH");
                newSkills.add(us);
            }
        }

        List<String> learnSkills = body.getOrDefault("learnSkills", List.of());
        for (String skill : learnSkills) {
            if (!skill.isBlank()) {
                UserSkill us = new UserSkill();
                us.setUserId(userId);
                us.setSkill(skill.trim());
                us.setType("LEARN");
                newSkills.add(us);
            }
        }

        userSkillRepository.saveAll(newSkills);
        return ResponseEntity.ok(Map.of("message", "Skills saved", "count", newSkills.size()));
    }
}
