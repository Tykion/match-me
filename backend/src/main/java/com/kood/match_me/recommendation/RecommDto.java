package com.kood.match_me.recommendation;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommDto {
    private UUID recommId;
    private UUID userId;
    private UUID recommendedUserId;
    private float matchScore;
    private boolean dismissed;
    private LocalDateTime createdAt;

    // Additional fields that might be useful for the frontend
    private String recommendedUserName;
    private String recommendedUserProfilePicture;
}