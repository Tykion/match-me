package com.kood.match_me.profile;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Getter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProfileDto {

    private UUID profileId;
    private UUID userId;
    private String firstName;
    private String lastName;
    private String aboutMe;
    private boolean hasProfilePicture;
    private LocalDateTime profilePictureLastUpdated;
    private String preferences;

    // Static converter method
    public static ProfileDto fromEntity(ProfileEntity entity) {
        return ProfileDto.builder()
                .profileId(entity.getProfileId())
                .userId(entity.getUser() != null ? entity.getUser().getId() : null)
                .firstName(entity.getFirstName())
                .lastName(entity.getLastName())
                .aboutMe(entity.getAboutMe())
                .hasProfilePicture(entity.isHasProfilePicture())
                .profilePictureLastUpdated(entity.getProfilePictureLastUpdated())
//                .preferences(entity.getPreferences())
                .build();
    }

    public ProfileEntity toEntity() {
        ProfileEntity entity = new ProfileEntity();
        entity.setProfileId(this.profileId);
        // We can't directly set the user from just a userId, so this needs to be handled separately
        // The user will need to be fetched and set by the service layer
        entity.setFirstName(this.firstName);
        entity.setLastName(this.lastName);
        entity.setAboutMe(this.aboutMe);
        entity.setHasProfilePicture(this.hasProfilePicture);
        entity.setProfilePictureLastUpdated(this.profilePictureLastUpdated);
//        entity.setPreferences(this.preferences);
        return entity;
    }
}