package com.walkingbuddy.chat_service.repository;

import com.walkingbuddy.chat_service.entity.Message;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByMatchIdOrderByCreatedAtAsc(Long matchId);

    @Query("SELECT m FROM Message m WHERE m.matchId = :matchId " +
            "ORDER BY m.createdAt DESC LIMIT 50")
    List<Message> findLast50Messages(@Param("matchId") Long matchId);

    long countByMatchIdAndReceiverIdAndIsReadFalse(Long matchId, Long receiverId);

    @Modifying
    @Query("UPDATE Message m SET m.isRead = true " +
            "WHERE m.matchId = :matchId " +
            "AND m.receiverId = :userId " +
            "AND m.isRead = false")
    int markMessagesAsRead(
            @Param("matchId") Long matchId,
            @Param("userId")  Long userId
    );
}