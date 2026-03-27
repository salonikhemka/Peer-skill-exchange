package com.peerskill.controller;

import com.peerskill.entity.Session;
import com.peerskill.repository.SessionRepository;
import com.peerskill.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Lists sessions and allows marking them as complete.
 *
 * State machine: SCHEDULED → COMPLETED
 * Only a participant (sender or receiver) can mark a session complete.
 */
@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    @Autowired private SessionRepository sessionRepository;
    @Autowired private UserRepository userRepository;

    private Long currentUserId(Authentication auth) {
        return (Long) auth.getPrincipal();
    }

    /**
     * GET /api/sessions
     * Returns all sessions where the current user is either sender or receiver.
     * Sessions from both roles are merged into one list.
     */
    @GetMapping
    public ResponseEntity<?> getSessions(Authentication auth) {
        Long userId = currentUserId(auth);

        // findBySenderIdOrReceiverId requires the same userId parameter twice
        // (Spring Data JPA matches the first param to senderId, second to receiverId)
        List<Session> sessions = sessionRepository.findBySenderIdOrReceiverId(userId, userId);

        List<Map<String, Object>> result = sessions.stream().map(session -> {
            // Determine who the "other person" is for this session
            Long partnerId = session.getSenderId().equals(userId)
                ? session.getReceiverId() : session.getSenderId();
            String partnerName = userRepository.findById(partnerId)
                .map(u -> u.getName()).orElse("Unknown");

            return Map.<String, Object>of(
                "id",           session.getId(),
                "partnerId",    partnerId,
                "partnerName",  partnerName,
                "topic",        session.getTopic() != null ? session.getTopic() : "",
                "mode",         session.getMode() != null ? session.getMode() : "",
                "proposedTime", session.getProposedTime() != null ? session.getProposedTime() : "",
                "status",       session.getStatus(),
                "createdAt",    session.getCreatedAt().toString()
            );
        }).collect(Collectors.toList());

        return ResponseEntity.ok(result);
    }

    /**
     * PUT /api/sessions/{id}/complete
     * Mark a session as COMPLETED. Both participants can trigger this.
     */
    @PutMapping("/{id}/complete")
    public ResponseEntity<?> markComplete(@PathVariable Long id, Authentication auth) {
        Long userId = currentUserId(auth);

        return sessionRepository.findById(id).map(session -> {
            // Only a participant can mark complete
            boolean isParticipant = session.getSenderId().equals(userId)
                || session.getReceiverId().equals(userId);

            if (!isParticipant) {
                return ResponseEntity.status(403).body(Map.of("error", "Not a participant in this session"));
            }
            if (!"SCHEDULED".equals(session.getStatus())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Session is not SCHEDULED"));
            }

            // Transition: SCHEDULED → COMPLETED
            session.setStatus("COMPLETED");
            sessionRepository.save(session);
            return ResponseEntity.ok(Map.of("message", "Session marked as completed"));
        }).orElse(ResponseEntity.notFound().build());
    }
}
