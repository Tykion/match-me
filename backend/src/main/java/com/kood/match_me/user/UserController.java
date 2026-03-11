package com.kood.match_me.user;

import com.kood.match_me.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;


@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    public ResponseEntity<UserEntity> createUser(@RequestBody UserEntity user) {
        return ResponseEntity.ok(userService.createUser(user));
    }

    @GetMapping({"/{userId}"})
    @PreAuthorize("@access.canAccess(principal.id, #userId)")
    public ResponseEntity<UserDto> getUserById(@PathVariable UUID userId) {
        return ResponseEntity.ok(UserDto.fromEntity(userService.getUserById(userId)));
    }

    public UserDto getUserByEmail(String email) {
        return userService.getUserByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with Email: " + email));
    }

    @GetMapping
    public List<UserDto> getAllUsers() {
        return userService.getAllUsers();
    }

    @PatchMapping("/{userId}")
    public ResponseEntity<Void> updateUser(@PathVariable UUID userId, @RequestBody UserUpdateDto update) {
        userService.updateUser(userService.findById(userId), update);
        return new ResponseEntity<>(HttpStatus.OK);
    }

    public void deleteUser(UUID userId) {
        userService.deleteUser(userId);
    }

    public UserDto updateProfileCompletionStatus(UUID userId, boolean isCompleted) {
        return userService.updateProfileCompletionStatus(userId, isCompleted);
    }

    @GetMapping(value = "/{userId}/bio")
    @PreAuthorize("@access.canAccess(principal.id, #userId)")
    public ResponseEntity<UserBioDto> getUserBio(@PathVariable UUID userId) {
        return ResponseEntity.ok(UserBioDto.fromUser(userService.getUserById(userId)));
    }

    @GetMapping("/{userId}/profile")
    @PreAuthorize("@access.canAccess(principal.id, #userId)")
    public ResponseEntity<UserProfileDto> getUserProfile(@PathVariable UUID userId) {
        UserProfileDto profile = userService.getUserProfileById(userId);
        return ResponseEntity.ok(profile);
    }
}
