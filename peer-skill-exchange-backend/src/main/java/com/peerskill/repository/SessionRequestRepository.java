package com.peerskill.repository;

import com.peerskill.entity.SessionRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for session requests.
 *
 * - findByReceiverIdAndStatus: powers the inbox (PENDING requests you received)
 * - findBySenderId: powers the "Sent" tab
 */
@Repository
public interface SessionRequestRepository extends JpaRepository<SessionRequest, Long> {
    List<SessionRequest> findByReceiverIdAndStatus(Long receiverId, String status);
    List<SessionRequest> findBySenderId(Long senderId);
}
