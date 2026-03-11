package com.kood.match_me.profilepicture;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.kood.match_me.profile.ProfileEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "profile_pictures")
public class ProfilePicEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "profilepic_id", updatable = false, nullable = false)
    private UUID profilePicId;

    @OneToOne
    @JoinColumn(name = "profile_id")
    @JsonBackReference
    private ProfileEntity profile;

    private String imageName;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;
}