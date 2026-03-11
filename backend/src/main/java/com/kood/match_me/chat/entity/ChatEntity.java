package com.kood.match_me.chat.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.kood.match_me.connection.Connection;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;


@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "chats")
public class ChatEntity {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "connection_id", referencedColumnName = "connect_id", nullable = false)
    private Connection connection;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToMany(mappedBy = "chat", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    @Builder.Default
    private List<MessageEntity> messages = new ArrayList<>();

    @OneToOne(mappedBy = "chat", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnore
    private TypingStatusEntity typingStatus;


    public void addMessage(MessageEntity message) {
        messages.add(message);
        message.setChat(this);
        this.updatedAt = LocalDateTime.now();
    }


    public boolean removeMessage(MessageEntity message) {
        boolean removed = messages.remove(message);
        if (removed) {
            message.setChat(null);
            this.updatedAt = LocalDateTime.now();
        }
        return removed;
    }


    public void setTypingStatus(TypingStatusEntity typingStatus) {
        this.typingStatus = typingStatus;
        if (typingStatus != null) {
            typingStatus.setChat(this);
        }
    }
}