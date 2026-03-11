package com.kood.match_me.user;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class UserProfileDto {
    private UUID userId;
    private String aboutMe;

    public static UserProfileDto fromUser(UserEntity user) {
        return new UserProfileDto(
                user.getId(),
                user.getProfile().getAboutMe()
        );
    }
}
