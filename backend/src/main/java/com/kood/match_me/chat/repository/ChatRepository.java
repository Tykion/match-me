package com.kood.match_me.chat.repository;

import com.kood.match_me.chat.entity.ChatEntity;
import com.kood.match_me.connection.Connection;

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
public interface ChatRepository extends JpaRepository<ChatEntity, UUID> {

    /**
     * Finds all chats associated with a specific user ID through connections.
     * This includes both requester and receiver roles in the connection.
     */
    @Query("SELECT c FROM ChatEntity c JOIN c.connection con WHERE con.requester.id = :userId OR con.receiver.id = :userId")
    List<ChatEntity> findAllChatsByUserId(@Param("userId") UUID userId);

    /**
     * Finds all chats associated with a specific user ID through connections with pagination.
     * This includes both requester and receiver roles in the connection.
     */
    @Query("SELECT c FROM ChatEntity c JOIN c.connection con WHERE con.requester.id = :userId OR con.receiver.id = :userId")
    Page<ChatEntity> findAllChatsByUserId(@Param("userId") UUID userId, Pageable pageable);

    /**
     * Finds all chats associated with a specific user ID through connections that are in 'ACCEPTED' status.
     */
    @Query("SELECT c FROM ChatEntity c JOIN c.connection con WHERE (con.requester.id = :userId OR con.receiver.id = :userId) AND con.status = 'ACCEPTED'")
    List<ChatEntity> findAllChatsByUserIdWithAcceptedStatus(@Param("userId") UUID userId);

    /**
     * Checks if a chat exists between two users based on the connection IDs.
     * It checks both directions (requester to receiver and vice versa).
     */
    @Query("SELECT COUNT(c) > 0 FROM ChatEntity c WHERE " +
            "(c.connection.requester.id = :user1Id AND c.connection.receiver.id = :user2Id) OR " +
            "(c.connection.requester.id = :user2Id AND c.connection.receiver.id = :user1Id)")
    boolean existsChatBetweenUsers(@Param("user1Id") UUID user1Id, @Param("user2Id") UUID user2Id);

    /**
     * Finds a chat by its connection ID. This will return the chat related to a specific connection.
     */
    Optional<ChatEntity> findByConnectionConnectId(UUID connectId);

    /**
     * Finds a chat by its ID and verifies that the given user has access to it.
     * The user must be either the requester or receiver in the connection.
     */
    @Query("SELECT c FROM ChatEntity c JOIN c.connection con WHERE c.id = :chatId AND (con.requester.id = :userId OR con.receiver.id = :userId)")
    Optional<ChatEntity> findByIdAndUserId(@Param("chatId") UUID chatId, @Param("userId") UUID userId);

    /**
     * Counts the total number of chats a user has across all their connections.
     */
    @Query("SELECT COUNT(c) FROM ChatEntity c JOIN c.connection con WHERE con.requester.id = :userId OR con.receiver.id = :userId")
    long countChatsByUserId(@Param("userId") UUID userId);

    List<ChatEntity> findByConnection(Connection connection);

    @Modifying
    @Query("DELETE FROM ChatEntity c WHERE c.connection = :connection")
    void deleteByConnection(@Param("connection") Connection connection);
}
