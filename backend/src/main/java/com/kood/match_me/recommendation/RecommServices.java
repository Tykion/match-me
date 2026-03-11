package com.kood.match_me.recommendation;

import com.kood.match_me.bio.Bio;
import com.kood.match_me.connection.Connection;
import com.kood.match_me.connection.ConnectionRepository;
import com.kood.match_me.connection.ConnectionStatus;
import com.kood.match_me.connection.DismissalType;
import com.kood.match_me.connection.DismissedRelationship;
import com.kood.match_me.connection.DismissedRepository;
import com.kood.match_me.notification.NotificationService;
import com.kood.match_me.notification.NotificationType;
import com.kood.match_me.user.UserEntity;
import com.kood.match_me.user.UserRepository;
import com.kood.match_me.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RecommServices {

    private final RecommRepository recommRepository;
    private final UserRepository userRepository;
    private final ConnectionRepository connectionRepository;
    private final DismissedRepository dismissedRepository;
    private final UserService userService;
    private final NotificationService notificationService;

    @Transactional
    public List<UUID> getRecommendations(UserEntity user) {
        Bio bio = user.getBio();
        List<UserEntity> potentialMatches = recommRepository.findMatches(
                user.getId(),
                bio.getGender(),
                bio.getGenderPreference(),
                bio.getRelationshipPreference(),
                bio.getAge(),
                bio.getMinAgePreference(),
                bio.getMaxAgePreference()
        );

        List<UUID> matches = potentialMatches.stream()
                .map(match -> new ScoredUser(match, calculateScore(bio, match.getBio())))
                        .sorted(Comparator
                                .comparingInt(ScoredUser::getScore).reversed()
                                .thenComparing(scoredUser -> potentialMatches.indexOf(scoredUser.getUser())))
                        .limit(10)
                        .map(ScoredUser::getUserId)
                        .collect(Collectors.toList());

        saveRecommendations(user, matches);
        return matches;
    }

    @Transactional
    public void saveRecommendations(UserEntity user, List<UUID> recommendations) {
        user = userService.findById(user.getId());

        List<UserEntity> recommendedUsers = userRepository.findAllById(recommendations);

        List<RecommEntity> newRecommendations = new ArrayList<>();
        for (UserEntity recommendedUser : recommendedUsers) {
            RecommEntity rec = RecommEntity.builder()
                    .user(user)
                    .recommendedUser(recommendedUser)
                    .createdAt(LocalDateTime.now())
                    .build();
            newRecommendations.add(rec);
        }
        user.getRecommendations().clear();
        user.getRecommendations().addAll(newRecommendations);
        userRepository.save(user);
    }

    private int calculateScore(Bio userBio, Bio matchBio) {
        int score = 0;

        int ageDiff = Math.abs(
                userBio.getAge() - (userBio.getMinAgePreference() +
                (userBio.getMaxAgePreference() - matchBio.getMaxAgePreference()) / 2)
        );

//        int ageDiff = Math.abs(userBio.getAge() - matchBio.getAge());
        score -= ageDiff;

        Set<String> commonInterests = new HashSet<>(userBio.getInterests());
        commonInterests.retainAll(matchBio.getInterests());

        score += commonInterests.size();

        return score;
    }

    @Scheduled(fixedRate = 3600000)
    @Transactional
    public void deleteOldRecommendations() {
        LocalDateTime cutoff = LocalDateTime.now().minusHours(24);
        recommRepository.deleteByCreatedAtBefore(cutoff);
    }

    @RequiredArgsConstructor
    public static class ScoredUser {
        private final UserEntity user;
        private final int score;

        UserEntity getUser() { return user; }
        UUID getUserId() { return user.getId(); }
        int getScore() { return score; }
    }



    /**
     * Convert entity to DTO
     */
    private RecommDto convertToDto(RecommEntity recommendation) {
        UserEntity recommendedUser = recommendation.getRecommendedUser();
        String profilePicUrl = null;
        String userName = null;

        if (recommendedUser != null) {
            userName = recommendedUser.getUsername();
            if (recommendedUser.getProfile() != null &&
                    recommendedUser.getProfile().isHasProfilePicture()) {
                // Logic to get profile picture URL
                profilePicUrl = "/api/profiles/" + recommendedUser.getId() + "/picture";
            }
        }

        assert recommendedUser != null;
        return RecommDto.builder()
                .recommId(recommendation.getRecommId())
                .userId(recommendation.getUser().getId())
                .recommendedUserId(recommendedUser.getId())
                .createdAt(recommendation.getCreatedAt())
                .recommendedUserName(userName)
                .recommendedUserProfilePicture(profilePicUrl)
                .build();
    }

    /**
     * Find potential matches for a user
     */
    private List<UserEntity> findPotentialMatches(UserEntity user) {
        // Implement logic to find potential matches
        // This is just a placeholder implementation
        return userRepository.findAll().stream()
                .filter(u -> !u.getId().equals(user.getId()))
                .collect(Collectors.toList());
    }

    public void dismissRecommendation(UserEntity currentUser, UUID dismissedUserId) {

        Optional<Connection> existingConnectionOpt = connectionRepository
            .findByUsers(currentUser.getId(), dismissedUserId);

        if (existingConnectionOpt.isPresent()) {
            Connection existingConnection = existingConnectionOpt.get();

            if (existingConnection.getStatus() == ConnectionStatus.PENDING) {
                existingConnection.setStatus(ConnectionStatus.REJECTED);
                existingConnection.setUpdatedAt(LocalDateTime.now());
                connectionRepository.save(existingConnection);
            }
        }

        if (dismissedUserId == null) {
            throw new IllegalArgumentException("Dismissed User ID cannot be null");
        }

        if (currentUser.getId() == null) {
            throw new IllegalArgumentException("Current User ID cannot be null");
        }

        DismissedRelationship dismissal = DismissedRelationship.builder()
                .user(currentUser)
                .dismissedUserId(dismissedUserId)
                .dismissalType(DismissalType.RECOMMENDATION)
                .build();
        dismissedRepository.save(dismissal);
    }

    public void acceptRecommendation(UserEntity currentUser, UUID acceptedUserId) {

        UserEntity otherUser = userRepository.findById(acceptedUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Optional<Connection> existingConnectionOpt = connectionRepository
                .findByUsers(currentUser.getId(), acceptedUserId);

        Connection newConnection = Connection.builder()
                .requester(currentUser)
                .receiver(otherUser)
                .status(ConnectionStatus.PENDING)
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();

        connectionRepository.save(newConnection);

        notificationService.sendNotificationToUser(
                NotificationType.CONNECTION_REQUEST, null, otherUser.getUsername());
    }

    /**
     * Calculate match score between two users
     */
//    private float calculateMatchScore(UserEntity user1, UserEntity user2) {
//        // Implement matching algorithm
//        // This is just a placeholder implementation
//        ProfileEntity profile1 = user1.getProfile();
//        ProfileEntity profile2 = user2.getProfile();
//
//        if (profile1 == null || profile2 == null) {
//            return 0.0f;
//        }
//
//        // Example: Simple matching algorithm based on profile data
//        float score = 0.0f;
//
//        // Additional matching logic would go here
//        // For example, comparing interests, location proximity, etc.
//
//        return Math.min(score, 100.0f);
//    }
}