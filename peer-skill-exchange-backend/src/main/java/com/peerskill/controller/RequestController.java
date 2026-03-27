package com.peerskill.controller;

import com.peerskill.entity.Session;
import com.peerskill.entity.SessionRequest;
import com.peerskill.repository.SessionRepository;
import com.peerskill.repository.SessionRequestRepository;
import com.peerskill.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handles the session request lifecycle: send, inbox, accept, decline.
 *
 * State machine (study this for interviews):
 *   PENDING → ACCEPTED : receiver clicks Accept → a Session is created with status SCHEDULED
 *   PENDING → DECLINED : receiver clicks Decline → no Session is created
 *
 * Why create a separate Session record on Accept?
 * Because SessionRequest stores the negotiation/intent, while Session
 * stores the confirmed, actionable appointment. This separation means
 * you can add messaging or renegotiation to requests without touching sessions.
 */
@RestController
@RequestMapping("/api/requests")
public class RequestController {

    @Autowired private SessionRequestRepository requestRepository;
    @Autowired private SessionRepository sessionRepository;
    @Autowired private UserRepository userRepository;

    private Long currentUserId(Authentication auth) {
        return (Long) auth.getPrincipal();
    }

    /**
     * POST /api/requests
     * Send a session request to another user.
     * Body: { receiverId, topic, mode, proposedTime, message }
     */
    @PostMapping
    public ResponseEntity<?> sendRequest(@RequestBody Map<String, Object> body,
                                         Authentication auth) {
        Long senderId = currentUserId(auth);

        SessionRequest req = new SessionRequest();
        req.setSenderId(senderId);
        req.setReceiverId(Long.valueOf(body.get("receiverId").toString()));
        req.setTopic((String) body.get("topic"));
        req.setMode((String) body.get("mode"));
        req.setProposedTime((String) body.getOrDefault("proposedTime", ""));
        req.setMessage((String) body.getOrDefault("message", ""));
        req.setStatus("PENDING");

        SessionRequest saved = requestRepository.save(req);
        return ResponseEntity.ok(Map.of("id", saved.getId(), "status", saved.getStatus()));
    }

    /**
     * GET /api/requests/inbox
     * Returns PENDING requests received by the current user.
     * Each item includes the sender's name for display.
     */
    @GetMapping("/inbox")
    public ResponseEntity<?> inbox(Authentication auth) {
        Long userId = currentUserId(auth);
        List<SessionRequest> requests = requestRepository.findByReceiverIdAndStatus(userId, "PENDING");
        return ResponseEntity.ok(enrichRequests(requests));
    }

    /**
     * GET /api/requests/sent
     * Returns all requests sent by the current user (all statuses).
     */
    @GetMapping("/sent")
    public ResponseEntity<?> sent(Authentication auth) {
        Long userId = currentUserId(auth);
        List<SessionRequest> requests = requestRepository.findBySenderId(userId);
        return ResponseEntity.ok(enrichRequests(requests));
    }

    /**
     * PUT /api/requests/{id}/accept
     * Transitions request to ACCEPTED and creates a Session with SCHEDULED status.
     * Only the receiver of the request can accept it.
     */
    @PutMapping("/{id}/accept")
    public ResponseEntity<?> accept(@PathVariable Long id, Authentication auth) {
        Long userId = currentUserId(auth);

        return requestRepository.findById(id).map(req -> {
            // Security check: only the receiver can accept
            if (!req.getReceiverId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
            }
            if (!"PENDING".equals(req.getStatus())) {
                return ResponseEntity.badRequest().body(Map.of("error", "Request is not PENDING"));
            }

            // Transition state: PENDING → ACCEPTED
            req.setStatus("ACCEPTED");
            requestRepository.save(req);

            // Create the Session record (SCHEDULED)
            Session session = new Session();
            session.setRequestId(req.getId());
            session.setSenderId(req.getSenderId());
            session.setReceiverId(req.getReceiverId());
            session.setTopic(req.getTopic());
            session.setMode(req.getMode());
            session.setProposedTime(req.getProposedTime());
            session.setStatus("SCHEDULED");
            sessionRepository.save(session);

            return ResponseEntity.ok(Map.of("message", "Request accepted, session created"));
        }).orElse(ResponseEntity.notFound().build());
    }

    /**
     * PUT /api/requests/{id}/decline
     * Transitions request to DECLINED. No session is created.
     */
    @PutMapping("/{id}/decline")
    public ResponseEntity<?> decline(@PathVariable Long id, Authentication auth) {
        Long userId = currentUserId(auth);

        return requestRepository.findById(id).map(req -> {
            if (!req.getReceiverId().equals(userId)) {
                return ResponseEntity.status(403).body(Map.of("error", "Not authorized"));
            }
            req.setStatus("DECLINED");
            requestRepository.save(req);
            return ResponseEntity.ok(Map.of("message", "Request declined"));
        }).orElse(ResponseEntity.notFound().build());
    }

    /** Enrich request list with sender and receiver names for frontend display */
    private List<Map<String, Object>> enrichRequests(List<SessionRequest> requests) {
        return requests.stream().map(req -> {
            String senderName = userRepository.findById(req.getSenderId())
                .map(u -> u.getName()).orElse("Unknown");
            String receiverName = userRepository.findById(req.getReceiverId())
                .map(u -> u.getName()).orElse("Unknown");

            return Map.<String, Object>of(
                "id",           req.getId(),
                "senderId",     req.getSenderId(),
                "senderName",   senderName,
                "receiverId",   req.getReceiverId(),
                "receiverName", receiverName,
                "topic",        req.getTopic(),
                "mode",         req.getMode(),
                "proposedTime", req.getProposedTime() != null ? req.getProposedTime() : "",
                "message",      req.getMessage() != null ? req.getMessage() : "",
                "status",       req.getStatus()
            );
        }).collect(Collectors.toList());
    }
}
