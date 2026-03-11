package com.kood.match_me.profilepicture;

import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@AllArgsConstructor
public class ProfilePicDto {
    private String profilePictureUrl;
    private LocalDateTime uploadDate;


    public static ProfilePicDto profilePictureDto(ProfilePicEntity picture) {
        return new ProfilePicDto(
                picture.getImageName(),
                picture.getUploadedAt()
        );
    }
}