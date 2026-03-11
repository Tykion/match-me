package com.kood.match_me.chat;

import com.kood.match_me.chat.Chatdto.*;
import com.kood.match_me.user.UserEntity;
import com.kood.match_me.exception.AccessDeniedException;
import com.kood.match_me.exception.ChatAlreadyExistsException;
import com.kood.match_me.exception.ChatNotFoundException;
import com.kood.match_me.exception.ConnectionNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Controller for chat operations, including RESTful endpoints and WebSocket messaging
 */
@RestController
@RequestMapping("/api/chats")
@RequiredArgsConstructor
@Slf4j
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate messagingTemplate;

    @GetMapping
    public ResponseEntity<List<ChatResponseDto>> getUserChats(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(chatService.getChatsByUserId(user.getId()));
    }

    /**
     * Gets a specific chat by ID
     */
    @GetMapping("/{chatId}")
    public ResponseEntity<ChatDetailDto> getChatById(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal UserEntity userEntity) {
        try {
            if (userEntity == null) {
                log.error("Authentication failed: User is null");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            ChatDetailDto chat = chatService.getChatById(chatId, userEntity.getId());
            return ResponseEntity.ok(chat);
        } catch (ChatNotFoundException e) {
            log.error("Chat not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ChatDetailDto(null, null, null, null, e.getMessage()));
        } catch (AccessDeniedException e) {
            log.error("Access denied: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ChatDetailDto(null, null, null, null, e.getMessage()));
        } catch (Exception e) {
            log.error("Error fetching chat by ID", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Checks if a chat exists between two users
     */
    @GetMapping("/exists")
    public ResponseEntity<ChatExistsDto> checkChatExists(
            @RequestParam UUID user1Id,
            @RequestParam UUID user2Id,
            @AuthenticationPrincipal UserEntity userEntity) {
        try {
            if (userEntity == null) {
                log.error("Authentication failed: User is null");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            // Validate that the current user is one of the users being checked
            if (!userEntity.getId().equals(user1Id) && !userEntity.getId().equals(user2Id)) {
                return ResponseEntity.status(HttpStatus.FORBIDDEN)
                        .body(new ChatExistsDto(false, "You can only check chats that involve yourself"));
            }

            boolean exists = chatService.chatExistsBetweenUsers(user1Id, user2Id);
            return ResponseEntity.ok(new ChatExistsDto(exists, null));
        } catch (Exception e) {
            log.error("Error checking if chat exists between users", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Creates a new chat for a connection
     */
    @PostMapping
    public ResponseEntity<ChatResponseDto> createChat(
            @Valid @RequestBody CreateChatRequest request,
            @AuthenticationPrincipal UserEntity userEntity) {
        try {
            if (userEntity == null) {
                log.error("Authentication failed: User is null");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            ChatResponseDto chat = chatService.createChat(request.getConnectionId(), userEntity.getId());
            return ResponseEntity.status(HttpStatus.CREATED).body(chat);
        } catch (ConnectionNotFoundException e) {
            log.error("Connection not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (ChatAlreadyExistsException e) {
            log.error("Chat already exists: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        } catch (Exception e) {
            log.error("Error creating chat", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Gets messages for a specific chat with pagination
     */
    @GetMapping("/{chatId}/messages")
    public ResponseEntity<PagedMessagesDto> getChatMessages(
            @PathVariable UUID chatId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @AuthenticationPrincipal UserEntity userEntity) {
        try {
            if (userEntity == null) {
                log.error("Authentication failed: User is null");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            PagedMessagesDto messages = chatService.getChatMessages(chatId, userEntity.getId(), page, size);
            return ResponseEntity.ok(messages);
        } catch (ChatNotFoundException e) {
            log.error("Chat not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (AccessDeniedException e) {
            log.error("Access denied: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        } catch (Exception e) {
            log.error("Error fetching chat messages", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Marks all messages in a chat as read
     */
    @PutMapping("/{chatId}/read")
    public ResponseEntity<StatusResponseDto> markAllMessagesAsRead(
            @PathVariable UUID chatId,
            @AuthenticationPrincipal UserEntity userEntity) {
        try {
            if (userEntity == null) {
                log.error("Authentication failed: User is null");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            int count = chatService.markAllMessagesAsRead(chatId, userEntity.getId());

            // Notify other participants that messages have been read
            messagingTemplate.convertAndSend(
                    "/topic/chat/" + chatId + "/read",
                    new ReadStatusDto(userEntity.getId(), true)
            );

            return ResponseEntity.ok(new StatusResponseDto(true, count + " messages marked as read"));
        } catch (ChatNotFoundException e) {
            log.error("Chat not found: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new StatusResponseDto(false, e.getMessage()));
        } catch (AccessDeniedException e) {
            log.error("Access denied: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new StatusResponseDto(false, e.getMessage()));
        } catch (Exception e) {
            log.error("Error marking messages as read", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new StatusResponseDto(false, "An error occurred while marking messages as read"));
        }
    }

    /**
     * Gets the unread message count for the current user
     */
    @GetMapping("/unread_count")
    public ResponseEntity<UnreadCountDto> getUnreadMessageCount(@AuthenticationPrincipal UserEntity userEntity) {
        try {
            if (userEntity == null) {
                log.error("Authentication failed: User is null");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
            }

            int count = chatService.getUnreadMessageCount(userEntity.getId());
            return ResponseEntity.ok(new UnreadCountDto(count));
        } catch (Exception e) {
            log.error("Error fetching unread message count", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * WebSocket endpoint for sending messages
     */
    @MessageMapping("/chat/{chatId}/send")
    public void sendMessage(
            @NotBlank @DestinationVariable UUID chatId,
            @Payload SendMessageRequest messageRequest) {
        chatService.sendMessage(chatId, messageRequest.getSenderId(), messageRequest.getContent());
    }

    /**
     * WebSocket endpoint for typing status updates
     */
    @MessageMapping("/chat/{chatId}/typing")
    public void updateTypingStatus(
            @DestinationVariable UUID chatId,
            @Payload TypingStatusRequest typingRequest) {
        try {
            chatService.updateTypingStatus(chatId, typingRequest.getUserId(), typingRequest.isTyping());

            // Broadcast typing status to chat
            messagingTemplate.convertAndSend(
                    "/topic/chat/" + chatId + "/typing",
                    new TypingStatusDto(typingRequest.getUserId(), typingRequest.isTyping(), null)
            );
        } catch (Exception e) {
            log.error("Error updating typing status via WebSocket", e);
        }
    }

    @GetMapping("/online")
    public ResponseEntity<List<OnlineStatusDto>> getOnlineUsers(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(chatService.getOnlineUsers(user));
    }
}