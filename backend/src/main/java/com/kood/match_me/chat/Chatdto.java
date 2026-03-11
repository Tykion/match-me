package com.kood.match_me.chat;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.kood.match_me.user.UserDto;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class Chatdto {

    /**
     * Response DTO for a list of chats
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatResponseDto {
        private UUID id;
        private UUID connectionId;
        private UserDto partner;
        private MessagePreviewDto lastMessage;
        private boolean online;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime updatedAt;

        private int unreadCount;
    }

    /**
     * User information in chat responses
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatUserDto {
        private UUID id;
        private String firstName;
        private String lastName;
        private String profilePictureUrl;
    }

    /**
     * Preview of the last message in a chat
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MessagePreviewDto {
        private UUID id;
        private UUID senderId;
        private String content;
        private boolean read;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime createdAt;
    }

    /**
     * Request DTO for creating a new chat
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateChatRequest {
        @NotNull(message = "Connection ID is required")
        private UUID connectionId;
    }

    /**
     * Detailed chat response with recent messages
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatDetailDto {
        private UUID id;
        private UUID connectionId;
        private ChatUserDto partner;
        private List<MessageDto> recentMessages;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime createdAt;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime updatedAt;

        private TypingStatusDto typingStatus;

        // Error message for error responses
        private String errorMessage;

        // Constructor for error responses
        public ChatDetailDto(UUID id, UUID connectionId, ChatUserDto partner, List<MessageDto> recentMessages, String errorMessage) {
            this.id = id;
            this.connectionId = connectionId;
            this.partner = partner;
            this.recentMessages = recentMessages;
            this.errorMessage = errorMessage;
            this.createdAt = null;
            this.updatedAt = null;
            this.typingStatus = null;
        }
    }

    /**
     * Message response DTO
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MessageDto {
        private UUID id;
        private UUID chatId;
        private UUID senderId;
        private ChatUserDto sender;
        private String content;
        private boolean read;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime createdAt;
    }

    /**
     * Request DTO for sending a message
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SendMessageRequest {
        @NotBlank(message = "Sender ID is required")
        private UUID senderId;

        @NotBlank(message = "Message content cannot be empty")
        private String content;
    }

    /**
     * Typing status DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TypingStatusDto {
        private UUID userId;
        @JsonProperty("isTyping")
        private boolean isTyping;

        @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
        private LocalDateTime lastTypingAt;
    }

    /**
     * Request DTO for updating typing status
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TypingStatusRequest {
        @NotNull(message = "User ID is required")
        private UUID userId;

        @JsonProperty("isTyping")
        private boolean isTyping;
    }

    /**
     * Paging information for message responses
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PagedMessagesDto {
        private List<MessageDto> messages;
        private int currentPage;
        private int totalPages;
        private long totalMessages;
        private boolean hasNext;
        private boolean hasPrevious;
    }

    /**
     * Paging information for chat responses
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PagedChatsDto {
        private List<ChatResponseDto> chats;
        private int currentPage;
        private int totalPages;
        private long totalChats;
        private boolean hasNext;
        private boolean hasPrevious;
    }

    /**
     * Unread message count response
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UnreadCountDto {
        private int count;
    }

    /**
     * Read status notification DTO
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReadStatusDto {
        private UUID userId;
        private boolean read;
    }

    /**
     * Generic status response
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StatusResponseDto {
        private boolean success;
        private String message;
    }

    /**
     * Response DTO to check if a chat exists between users
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatExistsDto {
        private boolean exists;
        private String message;
    }

    /**
     * Error message DTO for WebSocket communication
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ErrorDto {
        private String message;
    }

    @Data
    @AllArgsConstructor
    @NoArgsConstructor
    public static class OnlineStatusUpdate {
        private UUID userId;
        private boolean online;
        private LocalDateTime timestamp = LocalDateTime.now();
    }

    @Data
    @Builder
    public static class OnlineStatusDto {
        private UUID userId;
        private boolean online;
    }
}