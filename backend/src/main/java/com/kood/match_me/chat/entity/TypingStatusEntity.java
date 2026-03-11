package com.kood.match_me.chat.entity;

import com.kood.match_me.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;


@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "typing_status", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"chat_id", "user_id"}, name = "uk_chat_user")
})
public class TypingStatusEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", columnDefinition = "UUID")
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chat_id", referencedColumnName = "id", nullable = false)
    private ChatEntity chat;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", referencedColumnName = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "is_typing", nullable = false)
    @Builder.Default
    private boolean isTyping = false;

    @UpdateTimestamp
    @Column(name = "last_typing_at", nullable = false)
    private LocalDateTime lastTypingAt;


    public void setTypingStatus(boolean isTyping) {
        this.isTyping = isTyping;
        this.lastTypingAt = LocalDateTime.now();
    }


    public boolean isTypingStatusStale(int timeoutSeconds) {
        if (!isTyping) {
            return false;
        }

        LocalDateTime staleThreshold = LocalDateTime.now().minusSeconds(timeoutSeconds);
        return lastTypingAt.isBefore(staleThreshold);
    }


    public static TypingStatusEntity createFor(ChatEntity chat, UserEntity user) {
        return TypingStatusEntity.builder()
                .chat(chat)
                .user(user)
                .isTyping(false)
                .lastTypingAt(LocalDateTime.now())
                .build();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        TypingStatusEntity that = (TypingStatusEntity) o;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}