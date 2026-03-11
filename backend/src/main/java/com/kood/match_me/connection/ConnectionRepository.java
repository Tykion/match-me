package com.kood.match_me.connection;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConnectionRepository extends JpaRepository<Connection, UUID> {
    @Query("SELECT c FROM Connection c WHERE " +
       "(c.requester.id = :user1 AND c.receiver.id = :user2) OR " +
       "(c.requester.id = :user2 AND c.receiver.id = :user1)")
    Optional<Connection> findByUsers(@Param("user1") UUID user1, @Param("user2") UUID user2);

    @Query("SELECT c FROM Connection c WHERE (c.requester.id = :userId OR c.receiver.id = :userId) AND c.status = :status")
    Optional<List<Connection>> findConnectionsByUserIdAndStatus(@Param("userId") UUID userId, @Param("status") ConnectionStatus status);

    @Query("SELECT c FROM Connection c WHERE (c.receiver.id = :userId) AND c.status = :status")
    Optional<List<Connection>> findReceivedConnectionsByUserIdAndStatus(@Param("userId") UUID userId, @Param("status") ConnectionStatus status);

    @Query("SELECT con FROM Connection con WHERE con.status = 'ACCEPTED' AND con.connectId NOT IN " +
            "(SELECT chat.connection.connectId FROM ChatEntity chat)")
    List<Connection> findAcceptedConnectionsWithoutChat();

    @Query("SELECT c FROM Connection c WHERE (c.requester.id = :userId OR c.receiver.id = :userId)")
    Optional<List<Connection>> findConnectionsByUserId(@Param("userId") UUID userId);
}