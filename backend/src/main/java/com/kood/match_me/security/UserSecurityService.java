package com.kood.match_me.security;

import com.kood.match_me.connection.Connection;
import com.kood.match_me.connection.ConnectionRepository;
import com.kood.match_me.connection.ConnectionStatus;
import com.kood.match_me.exception.ResourceNotFoundException;
import com.kood.match_me.user.UserEntity;
import com.kood.match_me.user.UserRepository;
import com.kood.match_me.user.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service("access")
@RequiredArgsConstructor
public class UserSecurityService {
    private final ConnectionRepository connectionRepository;
    private final UserService userService;
    private final UserRepository userRepository;

    public boolean canAccess(UUID requesterId, UUID targetId) {
        if (requesterId == null || targetId == null) {
            return false;
        }

        if (requesterId.equals(targetId)) {
            return true;
        }

        Connection connection = connectionRepository.findByUsers(requesterId, targetId)
                .orElse(null);

        if (connection != null && (connection.getStatus() == ConnectionStatus.ACCEPTED ||
                isPendingForRequester(connection, requesterId, targetId))) {
            return true;
        } else if (isRecommended(requesterId, targetId)) {
            return true;
        }

        throw new ResourceNotFoundException("User with id " + targetId + " not found");
    }

    public boolean canAccessProfilePicture(UUID requesterId, UUID profilePictureId) {
        if (requesterId == null || profilePictureId == null) {
            return false;
        }

        UUID targetId = userRepository.findByProfileProfilePictureProfilePicId(profilePictureId)
                .map(UserEntity::getId)
                .orElseThrow(ResourceNotFoundException::new);

        return canAccess(requesterId, targetId);
    }

    public boolean isPendingForRequester(Connection connection, UUID requesterId, UUID targetId) {
        return connection.getStatus() == ConnectionStatus.PENDING &&
                connection.getReceiver().getId().equals(requesterId);
    }

    public boolean isRecommended(UUID requesterId, UUID targetId) {
        UserEntity user = userService.findById(requesterId);
        return user.getRecommendations().stream().anyMatch(recommendation ->
                recommendation.getRecommendedUser().getId().equals(targetId));
    }
}
