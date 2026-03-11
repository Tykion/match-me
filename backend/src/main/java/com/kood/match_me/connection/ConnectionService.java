package com.kood.match_me.connection;

import com.kood.match_me.chat.entity.ChatEntity;
import com.kood.match_me.chat.repository.ChatRepository;
import com.kood.match_me.chat.repository.MessageRepository;
import com.kood.match_me.chat.repository.TypingStatusRepository;
import com.kood.match_me.exception.AccessDeniedException;
import com.kood.match_me.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.kood.match_me.user.UserEntity;

import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ConnectionService {

    private final ConnectionRepository connectionRepository;
    private final DismissedRepository dismissedRepository;
    private final ChatRepository chatRepository;
    private final TypingStatusRepository typingStatusRepository;
    private final MessageRepository messageRepository;

    public List<ConnectionDto> getConnectionsByUserId(UUID id) {
        List<Connection> connections = findConnectionsByUserId(id);
        return convertToDto(connections);
    }

    public List<ConnectionDto> getAcceptedConnectionsByUserId(UUID id) {
        List<Connection> connections = findConnectionsByUserIdAndStatus(id, ConnectionStatus.ACCEPTED);
        return convertToDto(connections);
    }

    public List<Connection> findConnectionsByUserIdAndStatus(UUID id, ConnectionStatus status) {
        return connectionRepository.findConnectionsByUserIdAndStatus(id, status)
                .orElseThrow(() -> new ResourceNotFoundException("No accepted connections found"));
    }

    public List<Connection> findConnectionsByUserId(UUID id) {
        return connectionRepository.findConnectionsByUserId(id)
                .orElseThrow(() -> new ResourceNotFoundException("Connections not found"));
    }

    public Connection findConnectionById(UUID id) {
        return connectionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Connection not found with ID: " + id));
    }

    @Transactional
    public List<UUID> getPendingReceivedConnectionsForUser(UserEntity user) {

        List<Connection> pendingConnections = connectionRepository.findReceivedConnectionsByUserIdAndStatus(user.getId(), ConnectionStatus.PENDING)
                .orElse(new ArrayList<>());

        List<UUID> requesters = new ArrayList<>();
        if (!pendingConnections.isEmpty()) {
            pendingConnections.forEach(c -> {
                requesters.add(c.getRequester().getId());
            });
        }

        return requesters;
    }

    public void acceptReceivedConnectionRequest(UserEntity user, UUID acceptedUserId) {
        Connection connection = connectionRepository.findByUsers(user.getId(), acceptedUserId)
                .orElseThrow(() -> new ResourceNotFoundException("No pending connections found"));

        connection.setStatus(ConnectionStatus.ACCEPTED);
        connection.setUpdatedAt(LocalDateTime.now());
        connectionRepository.save(connection);
    }

    @Transactional
    public void disconnectUser(UUID connectId,  UserEntity currentUser) {
        Connection connection = connectionRepository.findById(connectId)
            .orElseThrow(() -> new RuntimeException("Connection not found"));

        UUID currentUserId = currentUser.getId();
        UUID requesterId = connection.getRequester().getId();
        UUID receiverId = connection.getReceiver().getId();

        if (!currentUserId.equals(requesterId) && !currentUserId.equals(receiverId)) {
            throw new AccessDeniedException("You are not authorized to disconnect this connection");
        }
            
        // change connection status to disconnected
        connection.setStatus(ConnectionStatus.DISCONNECTED);
        connectionRepository.save(connection);

        // delete chats, typingstatuses and messages from db
        List<ChatEntity> chats = chatRepository.findByConnection(connection);
        for (ChatEntity chat : chats) {
            UUID chatId = chat.getId();
            typingStatusRepository.deleteAllByChatId(chatId);
            messageRepository.deleteAllByChatId(chatId);
        }

        chatRepository.deleteByConnection(connection);

        UUID otherUserId = requesterId.equals(currentUserId)
                        ? receiverId
                        : requesterId;

        DismissedRelationship dismissal = DismissedRelationship.builder()
                .user(currentUser)
                .dismissedUserId(otherUserId)
                .dismissalType(DismissalType.CONNECTION)
                .build();
        dismissedRepository.save(dismissal);;
    }

    private List<ConnectionDto> convertToDto(List<Connection> connections) {
        List<ConnectionDto> connectionDtos = new ArrayList<>();

        for (Connection connection : connections) {
            connectionDtos.add(ConnectionDto.fromConnection(connection));
        }
        return connectionDtos;
    }
}