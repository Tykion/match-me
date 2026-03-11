package com.kood.match_me.currentUser;

import com.kood.match_me.location.*;
import com.kood.match_me.user.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Set;

@RestController
@RequestMapping("/api/me")
@RequiredArgsConstructor
public class CurrentUserController {
    private final UserService userService;
    private final LocationServices locationServices;

    @GetMapping
    public ResponseEntity<UserDto> getCurrentUser(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(UserDto.fromEntity(user));
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getCurrentUserProfile(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(UserProfileDto.fromUser(user));
    }

    @GetMapping("/bio")
    public ResponseEntity<UserBioDto> getCurrentUserBio(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(UserBioDto.fromUserIdAndBio(user.getId(), userService.getUserBio(user)));
    }

    @GetMapping("/interests")
    public ResponseEntity<Set<String>> getCurrentUserInterests(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(userService.getUserBio(user).getInterests());
    }

    @GetMapping("is_complete")
    public ResponseEntity<Boolean> getCurrentUserIsComplete(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(user.isProfileCompleted());
    }

    @PatchMapping
    public ResponseEntity<Void> updateUser(@AuthenticationPrincipal UserEntity user, @Valid @RequestBody UserUpdateDto userUpdates) {
        userService.updateUser(user, userUpdates);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    @GetMapping("/location")
    public ResponseEntity<LocationResponse> getLocation(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(LocationResponse.fromLocation(locationServices.getUserLocation(user)));
    }

    @PatchMapping("/location")
    public ResponseEntity<Void> updateLocation(@AuthenticationPrincipal UserEntity user,
                                               @RequestBody LocationUpdateRequest request) {
        locationServices.updateLocation(user, request);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/location/max_radius")
    public ResponseEntity<Object> getMaxRadius(@AuthenticationPrincipal UserEntity user) {
        return ResponseEntity.ok(Map.of("maxRadius", locationServices.getUserLocation(user).getMaxRadius()));
    }

    @PatchMapping("/location/max_radius")
    public ResponseEntity<Void> updateMaxRadius(@AuthenticationPrincipal UserEntity user,
                                                @RequestBody Integer maxRadius) {
        locationServices.updateUserMaxRadius(user, maxRadius);
        return ResponseEntity.ok().build();
    }
}
