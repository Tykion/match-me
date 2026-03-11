package com.kood.match_me.chat.repository;

import com.kood.match_me.chat.entity.MessageEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface MessageRepository extends JpaRepository<MessageEntity, UUID> {

    /**
     * Finds messages for a specific chat with pagination
     */
    Page<MessageEntity> findByChatIdOrderByCreatedAtDesc(UUID chatId, Pageable pageable);

    /**
     * Finds the most recent message in a chat
     */
    Optional<MessageEntity> findTopByChatIdOrderByCreatedAtDesc(UUID chatId);

    /**
     * Finds a specific number of recent messages in a chat
     */
    @Query("SELECT m FROM MessageEntity m WHERE m.chat.id = :chatId ORDER BY m.createdAt DESC")
    List<MessageEntity> findRecentMessagesByChatId(@Param("chatId") UUID chatId, Pageable pageable);

    /**
     * Counts unread messages for a user across all chats
     */
    @Query("SELECT COUNT(m) FROM MessageEntity m JOIN m.chat c JOIN c.connection con " +
            "WHERE m.read = false AND m.sender.id != :userId " +
            "AND (con.receiver.id = :userId OR con.requester.id = :userId)")
    int countUnreadMessagesForUser(@Param("userId") UUID userId);

    /**
     * Counts unread messages in a specific chat for a user
     */
    @Query("SELECT COUNT(m) FROM MessageEntity m WHERE m.chat.id = :chatId AND m.read = false AND m.sender.id != :userId")
    int countUnreadMessagesInChat(@Param("chatId") UUID chatId, @Param("userId") UUID userId);

    /**
     * Updates read status for all unread messages in a chat that were not sent by the user
     */
    @Modifying
    @Query("UPDATE MessageEntity m SET m.read = true WHERE m.chat.id = :chatId AND m.read = false AND m.sender.id != :userId")
    int markAllMessagesAsReadInChat(@Param("chatId") UUID chatId, @Param("userId") UUID userId);

    /**
     * Finds a message by ID and verifies it belongs to the specified chat
     */
    Optional<MessageEntity> findByMessageIdAndChatId(UUID messageId, UUID chatId);

    @Modifying
    @Query("DELETE FROM MessageEntity m WHERE m.chat.id = :chatId")
    void deleteAllByChatId(@Param("chatId") UUID chatId);
}