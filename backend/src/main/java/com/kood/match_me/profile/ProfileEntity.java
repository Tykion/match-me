package com.kood.match_me.profile;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.kood.match_me.profilepicture.ProfilePicEntity;
import com.kood.match_me.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "profiles")
@ToString(exclude = {"user", "profilePicture"})
public class ProfileEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "profile_id", updatable = false, nullable = false)
    private UUID profileId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private UserEntity user;

    @OneToOne(mappedBy = "profile", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference
    private ProfilePicEntity profilePicture;

    // Remove the direct userId field since it's now handled by the relationship
    // private UUID userId;

    @Column(name = "first_name", nullable = false)
    private String firstName;

    @Column(name = "last_name")
    private String lastName;

    @Column(name = "about_me", length = 500)
    private String aboutMe;

    @Column(name = "has_profile_picture", nullable = false)
    private boolean hasProfilePicture = false;

    @Column(name = "profile_picture_last_updated")
    private LocalDateTime profilePictureLastUpdated;
}