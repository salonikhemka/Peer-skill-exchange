package com.peerskill.repository;

import com.peerskill.entity.Session;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for confirmed sessions.
 *
 * findBySenderIdOrReceiverId: returns all sessions where the current user
 * is either the requester or the one who accepted — so both sides see the session.
 */
@Repository
public interface SessionRepository extends JpaRepository<Session, Long> {
    List<Session> findBySenderIdOrReceiverId(Long senderId, Long receiverId);
}
