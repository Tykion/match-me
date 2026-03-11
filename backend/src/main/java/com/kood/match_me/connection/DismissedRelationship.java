package com.kood.match_me.connection;

import com.kood.match_me.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Data
@Entity
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Table(
        name = "dismissed_relationships",
        indexes = @Index(name = "idx_dismissed_user", columnList = "user_id, dismissed_user_id")
)
public class DismissedRelationship {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "dismissed_user_id", nullable = false)
    private UUID dismissedUserId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private DismissalType dismissalType;
}
