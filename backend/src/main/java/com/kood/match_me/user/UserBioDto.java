package com.kood.match_me.user;

import com.kood.match_me.bio.Bio;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class UserBioDto {
    private UUID userId;
    private int age;
    private Integer minAgePreference;
    private Integer maxAgePreference;
    private String gender;
    private String genderPreference;
    private String relationshipPreference;

    public static UserBioDto fromUserIdAndBio(UUID userId, Bio bio) {
        return new UserBioDto(
                userId,
                bio.getAge(),
                bio.getMinAgePreference(),
                bio.getMaxAgePreference(),
                bio.getGender(),
                bio.getGenderPreference(),
                bio.getRelationshipPreference()
        );
    }

    public static UserBioDto fromUser(UserEntity user) {
        Bio bio = user.getBio();
        return new UserBioDto(
                user.getId(),
                bio.getAge(),
                bio.getMinAgePreference(),
                bio.getMaxAgePreference(),
                bio.getGender(),
                bio.getGenderPreference(),
                bio.getRelationshipPreference()
        );
    }
}
