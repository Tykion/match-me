package com.kood.match_me.chat.repository;

import com.kood.match_me.chat.entity.TypingStatusEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface TypingStatusRepository extends JpaRepository<TypingStatusEntity, UUID> {

    /**
     * Finds typing status for a specific user in a specific chat
     */
    Optional<TypingStatusEntity> findByChatIdAndUserId(UUID chatId, UUID userId);

    /**
     * Finds all typing statuses in a chat
     */
    List<TypingStatusEntity> findAllByChatId(UUID chatId);

    /**
     * Finds all active typing statuses in a chat after a specific time
     */
    List<TypingStatusEntity> findByChatIdAndIsTypingTrueAndLastTypingAtAfter(UUID chatId, LocalDateTime time);

    /**
     * Deletes typing status for a user in a chat
     */
    void deleteByChatIdAndUserId(UUID chatId, UUID userId);

    /**
     * Deletes all typing statuses for a chat
     */
    @Modifying
    @Query("DELETE FROM TypingStatusEntity t WHERE t.chat.id = :chatId")
    void deleteAllByChatId(@Param("chatId") UUID chatId);
}