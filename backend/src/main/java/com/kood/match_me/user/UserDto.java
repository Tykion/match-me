package com.kood.match_me.user;

import com.kood.match_me.profile.ProfileEntity;
import lombok.*;

import java.util.Optional;
import java.util.UUID;

@Getter
@AllArgsConstructor
@NoArgsConstructor
public class UserDto {
    private UUID userId;
    private String firstName;
    private String lastName;
    private String profilePictureUrl;

    public static UserDto fromEntity(UserEntity user) {
        ProfileEntity profile = user.getProfile();
        return new UserDto(
                user.getId(),
                profile.getFirstName(),
                profile.getLastName(),
                Optional.ofNullable(profile.getProfilePicture())
                        .map(picture -> "http://localhost:8080/api/profile_pictures/" + String.valueOf(picture.getProfilePicId()))
                        .orElse(null)
        );
    }
}
