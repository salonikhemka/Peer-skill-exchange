package com.peerskill.entity;

import jakarta.persistence.*;

/**
 * Represents a single skill for a user — either something they can TEACH or want to LEARN.
 */
@Entity
@Table(name = "user_skills")
public class UserSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 100)
    private String skill;

    @Column(nullable = false, length = 10)
    private String type;

    public UserSkill() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getSkill() { return skill; }
    public void setSkill(String skill) { this.skill = skill; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
}
