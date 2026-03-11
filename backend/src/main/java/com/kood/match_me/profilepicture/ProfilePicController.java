package com.kood.match_me.profilepicture;

import com.kood.match_me.user.UserEntity;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;
import java.util.UUID;

@RestController
@RequestMapping("/api/profile_pictures")
@RequiredArgsConstructor
public class ProfilePicController {

    private final ProfilePicServices profilePicServices;

    @PostMapping
    public ResponseEntity<String> uploadProfilePicture(
            @AuthenticationPrincipal UserEntity user,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(profilePicServices.uploadProfilePicture(user, file));
    }

    @GetMapping("/{profilePictureId}")
    @PreAuthorize("@access.canAccessProfilePicture(principal.id, #profilePictureId)")
    public ResponseEntity<Resource> getProfilePictureById(@PathVariable UUID profilePictureId) {
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_JPEG)
                .body(profilePicServices.getProfilePictureById(profilePictureId));
    }

    @DeleteMapping
    public ResponseEntity<Void> deleteProfilePicture(@AuthenticationPrincipal UserEntity user) {
        profilePicServices.deleteProfilePicture(user);
        return ResponseEntity.ok().build();
    }
}