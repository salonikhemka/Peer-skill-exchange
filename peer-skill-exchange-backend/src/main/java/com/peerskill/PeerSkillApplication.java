package com.peerskill;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the Peer Skill Exchange application.
 * Spring Boot auto-configures JPA, Security, and Web.
 */
@SpringBootApplication
public class PeerSkillApplication {
    public static void main(String[] args) {
        SpringApplication.run(PeerSkillApplication.class, args);
    }
}
