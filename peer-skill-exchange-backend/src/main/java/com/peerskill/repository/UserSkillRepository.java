package com.peerskill.repository;

import com.peerskill.entity.UserSkill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for user skills.
 *
 * Key operations:
 * - findByUserId: load all skills for a user (for profile display)
 * - deleteByUserId: wipe all skills before re-saving (replace strategy on profile update)
 */
@Repository
public interface UserSkillRepository extends JpaRepository<UserSkill, Long> {
    List<UserSkill> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
