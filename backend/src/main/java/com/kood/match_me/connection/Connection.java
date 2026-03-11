package com.kood.match_me.connection;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.kood.match_me.chat.entity.ChatEntity;
import com.kood.match_me.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "connections") // Changed to plural for convention
public class Connection {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "connect_id", nullable = false, updatable = false)
    private UUID connectId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "requester_id", referencedColumnName = "user_id", nullable = false)
    @JsonBackReference
    private UserEntity requester;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receiver_id", referencedColumnName = "user_id", nullable = false)
    @JsonBackReference
    private UserEntity receiver;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ConnectionStatus status; // Changed to Enum

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @OneToOne(mappedBy = "connection", cascade = CascadeType.ALL, orphanRemoval = true)
    private ChatEntity chat;

    @PrePersist
    public void onPrePersist() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void onPreUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public void setChat(ChatEntity chat) {
        this.chat = chat;
        if (chat != null && chat.getConnection() != this) {
            chat.setConnection(this);
        }
    }
}
