package com.kood.match_me.chat;

import com.kood.match_me.chat.Chatdto.*;
import com.kood.match_me.chat.entity.ChatEntity;
import com.kood.match_me.chat.entity.MessageEntity;
import com.kood.match_me.chat.entity.TypingStatusEntity;
import com.kood.match_me.exception.AccessDeniedException;
import com.kood.match_me.exception.ChatAlreadyExistsException;
import com.kood.match_me.exception.ChatNotFoundException;
import com.kood.match_me.exception.ConnectionNotFoundException;
import com.kood.match_me.chat.repository.ChatRepository;
import com.kood.match_me.chat.repository.MessageRepository;
import com.kood.match_me.chat.repository.TypingStatusRepository;
import com.kood.match_me.connection.Connection;
import com.kood.match_me.connection.ConnectionRepository;
import com.kood.match_me.connection.ConnectionStatus;
import com.kood.match_me.exception.ResourceNotFoundException;
import com.kood.match_me.notification.NotificationService;
import com.kood.match_me.notification.NotificationType;
import com.kood.match_me.profile.ProfileEntity;
import com.kood.match_me.user.UserDto;
import com.kood.match_me.user.UserEntity;
import com.kood.match_me.user.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class handling chat functionality including message management,
 * typing status, and chat retrieval operations.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ChatService {

    private final ChatRepository chatRepository;
    private final MessageRepository messageRepository;
    private final TypingStatusRepository typingStatusRepository;
    private final ConnectionRepository connectionRepository;
    private final UserRepository userRepository;
    private final SimpMessagingTemplate messagingTemplate;

    private static final int TYPING_STATUS_TIMEOUT_SECONDS = 10;
    private static final int DEFAULT_MESSAGE_PAGE_SIZE = 20;
    private final NotificationService notificationService;

    public List<OnlineStatusDto> getOnlineUsers(UserEntity user) {
        List<Connection> connections = connectionRepository
                .findConnectionsByUserIdAndStatus(user.getId(), ConnectionStatus.ACCEPTED)
                .orElse(new ArrayList<>());

        UUID userId = user.getId();
        return connections.stream().map(connection -> {
            UserEntity partner = connection.getRequester().getId().equals(userId)
                    ? connection.getReceiver()
                    : connection.getRequester();

            return OnlineStatusDto.builder()
                    .userId(partner.getId())
                    .online(partner.isOnline())
                    .build();
        })
                .toList();
    }

    @Transactional
    public void sendOnlineStatusUpdateToContacts(UserEntity user, boolean online) {
        List<Connection> connections = connectionRepository.findConnectionsByUserIdAndStatus(user.getId(), ConnectionStatus.ACCEPTED)
                .orElse(new ArrayList<>());

        List<UserEntity> contacts = new ArrayList<>();
        UUID userId = user.getId();
        connections.forEach(connection -> {
            contacts.add(connection.getRequester().getId().equals(userId)
                    ? connection.getReceiver()
                    : connection.getRequester()
            );
        });

        contacts.forEach(contact -> {
            notificationService.sendNotificationToUser(
                    NotificationType.ONLINE_STATUS_UPDATE,
                    new OnlineStatusDto(userId, online),
                    contact.getUsername()
            );
        });
    }

    @Transactional
    public List<ChatResponseDto> getChatsByUserId(UUID userId) {
        List<Connection> acceptedConnections =
                connectionRepository.findConnectionsByUserIdAndStatus(userId, ConnectionStatus.ACCEPTED)
                        .orElseThrow(() -> new ConnectionNotFoundException("Connections not found"));

        // Process each connection
        return acceptedConnections.stream().map(connection -> {
            // Determine the connected partner (user not requesting the chat)
            UserEntity partner = getPartnerUser(connection, userId);

            // Ensure a ChatEntity exists for this connection (or create a new one)
            ChatEntity chat = chatRepository.findByConnectionConnectId(connection.getConnectId())
                    .orElseGet(() -> {
                        // Create a new chat if none exists for this connection
                        ChatEntity newChat = ChatEntity.builder()
                                .connection(connection)
                                .build();
                        log.debug("Creating a new chat for connection ID: {}", connection.getConnectId());
                        return chatRepository.save(newChat); // Persist the new chat
                    });

            // Fetch the most recent message in the chat (if any)
            MessageEntity lastMessage = messageRepository
                    .findTopByChatIdOrderByCreatedAtDesc(chat.getId())
                    .orElse(null);  // No messages if none exist

            // Get the unread count for this user in the current chat
            int unreadCount = messageRepository.countUnreadMessagesInChat(chat.getId(), userId);

            // Return a populated ChatResponseDto
            return ChatResponseDto.builder()
                    .id(chat.getId())
                    .connectionId(connection.getConnectId())
                    .partner(UserDto.fromEntity(partner))
                    .lastMessage(lastMessage != null ? mapToMessagePreviewDto(lastMessage) : null)
                    .updatedAt(chat.getUpdatedAt())
                    .unreadCount(unreadCount)
                    .online(partner.isOnline())
                    .build();
        }).collect(Collectors.toList());  // Collect into a list
    }


    /**
     * Gets all user chats with pagination (including both accepted and pending)
     *
     * @param userId The ID of the user requesting their chats
     * @param page The page number (0-based)
     * @param size The page size
     * @return Paged chats results
     */
    @Transactional
    public PagedChatsDto getUserChatsWithPagination(UUID userId, int page, int size) {
        Objects.requireNonNull(userId, "User ID cannot be null");
        log.debug("Getting paginated chats for user: {}, page: {}, size: {}", userId, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "updatedAt"));
        Page<ChatEntity> chatPage = chatRepository.findAllChatsByUserId(userId, pageable);

        List<ChatResponseDto> chats = chatPage.getContent().stream().map(chat -> {
            Connection connection = chat.getConnection();
            UserEntity partner = getPartnerUser(connection, userId);

            MessageEntity lastMessage = messageRepository
                    .findTopByChatIdOrderByCreatedAtDesc(chat.getId())
                    .orElse(null);

            int unreadCount = messageRepository.countUnreadMessagesInChat(chat.getId(), userId);

            return ChatResponseDto.builder()
                    .id(chat.getId())
                    .connectionId(connection.getConnectId())
                    .partner(UserDto.fromEntity(partner))
                    .lastMessage(lastMessage != null ? mapToMessagePreviewDto(lastMessage) : null)
                    .updatedAt(chat.getUpdatedAt())
                    .unreadCount(unreadCount)
                    .build();
        }).collect(Collectors.toList());

        return PagedChatsDto.builder()
                .chats(chats)
                .currentPage(chatPage.getNumber())
                .totalPages(chatPage.getTotalPages())
                .totalChats(chatPage.getTotalElements())
                .hasNext(chatPage.hasNext())
                .hasPrevious(chatPage.hasPrevious())
                .build();
    }

    /**
     * Checks if a chat exists between two users
     *
     * @param user1Id First user ID
     * @param user2Id Second user ID
     * @return true if a chat exists, false otherwise
     */
    public boolean chatExistsBetweenUsers(UUID user1Id, UUID user2Id) {
        Objects.requireNonNull(user1Id, "First user ID cannot be null");
        Objects.requireNonNull(user2Id, "Second user ID cannot be null");
        log.debug("Checking if chat exists between users: {} and {}", user1Id, user2Id);

        return chatRepository.existsChatBetweenUsers(user1Id, user2Id);
    }

    /**
     * Gets a specific chat by ID
     *
     * @param chatId The ID of the chat to retrieve
     * @param userId The ID of the requesting user (for access control)
     * @return Detailed chat information including recent messages
     * @throws ChatNotFoundException if chat is not found
     * @throws AccessDeniedException if user doesn't have access to the chat
     */
    @Transactional
    public Chatdto.ChatDetailDto getChatById(UUID chatId, UUID userId) {
        Objects.requireNonNull(chatId, "Chat ID cannot be null");
        Objects.requireNonNull(userId, "User ID cannot be null");
        log.debug("Getting chat by ID: {} for user: {}", chatId, userId);

        ChatEntity chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ChatNotFoundException("Chat not found with ID: " + chatId));

        // Verify user has access to this chat
        Connection connection = chat.getConnection();
        if (!connection.getRequester().getId().equals(userId) && !connection.getReceiver().getId().equals(userId)) {
            log.warn("User {} attempted to access chat {} without permission", userId, chatId);
            throw new AccessDeniedException("You don't have access to this chat");
        }

        UserEntity partner = getPartnerUser(connection, userId);

        // Get recent messages
        List<MessageEntity> recentMessages = messageRepository.findRecentMessagesByChatId(
                chatId, PageRequest.of(0, DEFAULT_MESSAGE_PAGE_SIZE, Sort.by(Sort.Direction.DESC, "createdAt")));

        // Mark messages as read
        messageRepository.markAllMessagesAsReadInChat(chatId, userId);

        // Get typing status
        TypingStatusDto typingStatus = getActiveTypingStatus(chatId, partner.getId());

        return mapToChatDetailDto(chat, partner, recentMessages, typingStatus);
    }

    /**
     * Retrieves active typing status for a partner in a chat
     *
     * @param chatId The chat ID to check
     * @param partnerId The partner's user ID
     * @return Typing status DTO or null if not typing
     */
    private TypingStatusDto getActiveTypingStatus(UUID chatId, UUID partnerId) {
        List<TypingStatusEntity> activeTypingStatuses = typingStatusRepository
                .findByChatIdAndIsTypingTrueAndLastTypingAtAfter(
                        chatId, LocalDateTime.now().minusSeconds(TYPING_STATUS_TIMEOUT_SECONDS));

        if (activeTypingStatuses.isEmpty()) {
            return null;
        }

        // Find partner's typing status
        return activeTypingStatuses.stream()
                .filter(status -> status.getUser().getId().equals(partnerId))
                .findFirst()
                .map(status -> new TypingStatusDto(
                        partnerId,
                        status.isTyping(),
                        status.getLastTypingAt()
                ))
                .orElse(null);
    }

    /**
     * Creates a new chat for a connection and notifies both participants
     *
     * @param connectionId The ID of the connection to create a chat for
     * @param userId The ID of the requesting user
     * @return Chat response DTO with the newly created chat
     * @throws ChatAlreadyExistsException if chat already exists
     * @throws ConnectionNotFoundException if connection not found
     * @throws AccessDeniedException if user is not part of connection
     */
    @Transactional
    public ChatResponseDto createChat(UUID connectionId, UUID userId) {
        Objects.requireNonNull(connectionId, "Connection ID cannot be null");
        Objects.requireNonNull(userId, "User ID cannot be null");
        log.debug("Creating chat for connection: {} by user: {}", connectionId, userId);

        // Check if chat already exists
        Optional<ChatEntity> existingChat = chatRepository.findByConnectionConnectId(connectionId);
        if (existingChat.isPresent()) {
            log.warn("Attempted to create a chat for connection {} that already has a chat", connectionId);
            throw new ChatAlreadyExistsException("Chat already exists for connection: " + connectionId);
        }

        // Load connection and validate participant
        Connection connection = connectionRepository.findById(connectionId)
                .orElseThrow(() -> new ConnectionNotFoundException("Connection not found with ID: " + connectionId));

        if (!connection.getRequester().getId().equals(userId) && !connection.getReceiver().getId().equals(userId)) {
            log.warn("User {} attempted to create chat for connection {} they're not part of", userId, connectionId);
            throw new AccessDeniedException("You are not part of this connection");
        }

        // Verify the connection status is ACCEPTED
        if (connection.getStatus() != ConnectionStatus.ACCEPTED) {
            log.warn("Attempted to create chat for connection {} with status {}", connectionId, connection.getStatus());
            throw new IllegalStateException("Cannot create chat for a connection that is not accepted");
        }

        // Create new chat entity
        ChatEntity chat = ChatEntity.builder()
                .connection(connection)
                .build();

        ChatEntity savedChat = chatRepository.save(chat);

        log.debug("Created new chat with ID: {} for connection: {}", savedChat.getId(), connection.getConnectId());


        // Map to DTO
        UserEntity partner = getPartnerUser(connection, userId);
        ChatResponseDto dto = ChatResponseDto.builder()
                .id(savedChat.getId())
                .connectionId(connection.getConnectId())
                .partner(UserDto.fromEntity(partner))
                .updatedAt(savedChat.getUpdatedAt())
                .unreadCount(0)
                .build();

        // Notify both participants of the new chat
        String destination = "/queue/chats";
        messagingTemplate.convertAndSendToUser(
                connection.getRequester().getUsername(),
                destination,
                dto
        );
        messagingTemplate.convertAndSendToUser(
                connection.getReceiver().getUsername(),
                destination,
                dto
        );

        return dto;
    }

    /**
     * Gets messages for a chat with pagination
     *
     * @param chatId The ID of the chat
     * @param userId The ID of the requesting user
     * @param page The page number (0-based)
     * @param size The page size
     * @return Paged message results
     * @throws ChatNotFoundException if chat not found
     * @throws AccessDeniedException if user doesn't have access
     */
    @Transactional
    public PagedMessagesDto getChatMessages(UUID chatId, UUID userId, int page, int size) {
        Objects.requireNonNull(chatId, "Chat ID cannot be null");
        Objects.requireNonNull(userId, "User ID cannot be null");
        log.debug("Getting messages for chat: {}, user: {}, page: {}, size: {}", chatId, userId, page, size);

        // Verify user has access to chat
        ChatEntity chat = chatRepository.findByIdAndUserId(chatId, userId)
                .orElseThrow(() -> {
                    log.warn("User {} attempted to access messages for chat {} they don't have access to", userId, chatId);
                    return new ChatNotFoundException("Chat not found or access denied");
                });

        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<MessageEntity> messagePage = messageRepository.findByChatIdOrderByCreatedAtDesc(chatId, pageable);

        List<MessageDto> messages = messagePage.getContent().stream()
                .map(this::mapToMessageDto)
                .collect(Collectors.toList());

        return PagedMessagesDto.builder()
                .messages(messages)
                .currentPage(messagePage.getNumber())
                .totalPages(messagePage.getTotalPages())
                .totalMessages(messagePage.getTotalElements())
                .hasNext(messagePage.hasNext())
                .hasPrevious(messagePage.hasPrevious())
                .build();
    }

    /**
     * Sends a new message
     *
     * @param chatId The ID of the chat
     * @param senderId The ID of the message sender
     * @param content The message content
     * @throws ChatNotFoundException if chat not found
     * @throws ResourceNotFoundException if user not found
     * @throws AccessDeniedException if user doesn't have access to the chat
     */
    @Transactional
    public void sendMessage(UUID chatId, UUID senderId, String content) {
        log.debug("Sending message to chat: {} from user: {}", chatId, senderId);

        if (content.trim().isEmpty()) {
            throw new IllegalArgumentException("Message content cannot be empty");
        }

        ChatEntity chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ChatNotFoundException("Chat not found with ID: " + chatId));

        // Verify sender has access to chat
        Connection connection = chat.getConnection();
        if (!connection.getRequester().getId().equals(senderId) && !connection.getReceiver().getId().equals(senderId)) {
            log.warn("User {} attempted to send message to chat {} they don't have access to", senderId, chatId);
            throw new AccessDeniedException("You don't have access to this chat");
        }

        UserEntity sender = userRepository.findById(senderId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + senderId));

        // Create and save message
        MessageEntity message = MessageEntity.builder()
                .chat(chat)
                .sender(sender)
                .content(content)
                .read(false)
                .build();

        message.onPrePersist();
        MessageEntity savedMessage = messageRepository.save(message);
        log.debug("Saved new message with ID: {} in chat: {}", savedMessage.getMessageId(), chatId);

        // Update chat's updated_at timestamp
        chat.setUpdatedAt(LocalDateTime.now());
        chatRepository.save(chat);

        // Get partner to notify them
        UserEntity partner = getPartnerUser(connection, senderId);
        MessageDto messageDto = mapToMessageDto(savedMessage);

        try {
            notificationService.sendNotificationToUser(NotificationType.CHAT_MESSAGE, messageDto, partner.getUsername());
            messagingTemplate.convertAndSend("/topic/chat/" + chatId, messageDto);
        } catch (Exception e) {
            log.error("Error sending message via WebSocket", e);
            messagingTemplate.convertAndSend(
                    "/queue/errors/" + senderId,
                    new ErrorDto("Failed to send message: " + e.getMessage())
            );
        }
    }

    /**
     * Updates typing status
     *
     * @param chatId The ID of the chat
     * @param userId The ID of the typing user
     * @param isTyping Whether the user is typing
     * @throws ChatNotFoundException if chat not found
     * @throws ResourceNotFoundException if user not found
     * @throws AccessDeniedException if user doesn't have access to the chat
     */
    @Transactional
    public void updateTypingStatus(UUID chatId, UUID userId, boolean isTyping) {
        Objects.requireNonNull(chatId, "Chat ID cannot be null");
        Objects.requireNonNull(userId, "User ID cannot be null");
        log.debug("Updating typing status for user: {} in chat: {}, typing: {}", userId, chatId, isTyping);

        ChatEntity chat = chatRepository.findById(chatId)
                .orElseThrow(() -> new ChatNotFoundException("Chat not found with ID: " + chatId));

        // Verify user has access to chat
        Connection connection = chat.getConnection();
        if (!connection.getRequester().getId().equals(userId) && !connection.getReceiver().getId().equals(userId)) {
            log.warn("User {} attempted to update typing status in chat {} they don't have access to", userId, chatId);
            throw new AccessDeniedException("You don't have access to this chat");
        }

        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));

        TypingStatusEntity typingStatus = typingStatusRepository
                .findByChatIdAndUserId(chatId, userId)
                .orElseGet(() -> {
                    TypingStatusEntity newStatus = TypingStatusEntity.builder()
                            .chat(chat)
                            .user(user)
                            .build();
                    return newStatus;
                });

        typingStatus.setTyping(isTyping);
        typingStatus.setLastTypingAt(LocalDateTime.now());

        chat.setTypingStatus(typingStatus);
        chatRepository.save(chat);

        // Get partner to notify them about typing status
        UserEntity partner = getPartnerUser(connection, userId);

        // Create DTO and notify partner
        TypingStatusDto typingStatusDto = new TypingStatusDto(
                user.getId(),
                isTyping,
                typingStatus.getLastTypingAt()
        );

        messagingTemplate.convertAndSendToUser(
                partner.getUsername(),
                "/queue/typingStatus",
                typingStatusDto
        );
    }

    /**
     * Marks all messages in a chat as read
     *
     * @param chatId The ID of the chat
     * @param userId The ID of the user marking messages as read
     * @return Number of messages marked as read
     * @throws ChatNotFoundException if chat not found
     * @throws AccessDeniedException if user doesn't have access
     */
    @Transactional
    public int markAllMessagesAsRead(UUID chatId, UUID userId) {
        Objects.requireNonNull(chatId, "Chat ID cannot be null");
        Objects.requireNonNull(userId, "User ID cannot be null");
        log.debug("Marking all messages as read in chat: {} for user: {}", chatId, userId);

        // Verify user has access to chat
        ChatEntity chat = chatRepository.findByIdAndUserId(chatId, userId)
                .orElseThrow(() -> {
                    log.warn("User {} attempted to mark messages as read in chat {} they don't have access to", userId, chatId);
                    return new ChatNotFoundException("Chat not found or access denied");
                });

        int markedCount = messageRepository.markAllMessagesAsReadInChat(chatId, userId);
        log.debug("Marked {} messages as read in chat: {} for user: {}", markedCount, chatId, userId);

        if (markedCount > 0) {
            // Notify the sender that messages were read
            Connection connection = chat.getConnection();
            UserEntity partner = getPartnerUser(connection, userId);

            ReadStatusDto readStatusDto = new ReadStatusDto(userId, true);
            messagingTemplate.convertAndSendToUser(
                    partner.getUsername(),
                    "/queue/readStatus",
                    readStatusDto
            );
        }

        return markedCount;
    }

    /**
     * Gets unread message count for a user
     *
     * @param userId The ID of the user
     * @return Count of unread messages
     */
    public int getUnreadMessageCount(UUID userId) {
        Objects.requireNonNull(userId, "User ID cannot be null");
        log.debug("Getting unread message count for user: {}", userId);

        return messageRepository.countUnreadMessagesForUser(userId);
    }

    /**
     * Helper method to get the partner user in a connection
     *
     * @param connection The connection
     * @param userId The ID of the current user
     * @return The partner user entity
     */
    private UserEntity getPartnerUser(Connection connection, UUID userId) {
        if (connection.getRequester().getId().equals(userId)) {
            return connection.getReceiver();
        } else {
            return connection.getRequester();
        }
    }

    /**
     * Convert UserEntity to the UserDto expected by Chatdto objects
     *
     * @param userEntity The user entity to convert
     * @return UserDto (chat DTO version)
     */
    private ChatUserDto convertToUserDto(UserEntity userEntity) {
        ProfileEntity profile = userEntity.getProfile();
        return ChatUserDto.builder()
                .id(userEntity.getId())
                .firstName(userEntity.getProfile().getFirstName())
                .lastName(userEntity.getProfile().getLastName())
                .profilePictureUrl(profile.getProfilePicture() != null ?
                        "http://localhost:8080/api/profile_pictures/" + profile.getProfilePicture().getProfilePicId() : null)
                .build();
    }

    /**
     * Maps a message entity to DTO
     *
     * @param message The message entity
     * @return Message DTO
     */
    private MessageDto mapToMessageDto(MessageEntity message) {
        return MessageDto.builder()
                .id(message.getMessageId())
                .chatId(message.getChat().getId())
                .senderId(message.getSender().getId())
                .sender(convertToUserDto(message.getSender()))
                .content(message.getContent())
                .read(message.isRead())
                .createdAt(message.getCreatedAt())
                .build();
    }

    /**
     * Maps a message entity to preview DTO
     *
     * @param message The message entity
     * @return Message preview DTO
     */
    private MessagePreviewDto mapToMessagePreviewDto(MessageEntity message) {
        return MessagePreviewDto.builder()
                .id(message.getMessageId())
                .senderId(message.getSender().getId())
                .content(message.getContent())
                .read(message.isRead())
                .createdAt(message.getCreatedAt())
                .build();
    }

    /**
     * Maps a chat entity to detail DTO
     *
     * @param chat The chat entity
     * @param partner The partner user entity
     * @param messages List of message entities
     * @param typingStatus Typing status DTO
     * @return Chat detail DTO
     */
    private Chatdto.ChatDetailDto mapToChatDetailDto(
            ChatEntity chat,
            UserEntity partner,
            List<MessageEntity> messages,
            TypingStatusDto typingStatus) {

        List<MessageDto> messageDtos = messages.stream()
                .map(this::mapToMessageDto)
                .collect(Collectors.toList());

        return Chatdto.ChatDetailDto.builder()
                .id(chat.getId())
                .connectionId(chat.getConnection().getConnectId())
                .partner(convertToUserDto(partner))
                .recentMessages(messageDtos)
                .createdAt(chat.getCreatedAt())
                .updatedAt(chat.getUpdatedAt())
                .typingStatus(typingStatus)
                .build();
    }
}