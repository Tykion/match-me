package com.kood.match_me.profilepicture;

import com.kood.match_me.config.FileStorageConfig;
import com.kood.match_me.exception.ResourceNotFoundException;
import com.kood.match_me.profile.ProfileEntity;
import com.kood.match_me.profile.ProfileRepository;
import com.kood.match_me.user.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.*;
import org.springframework.http.converter.json.GsonBuilderUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProfilePicServices {

    private final ProfilePicRepository profilePicRepository;
    private final ProfileRepository profileRepository;
    private final FileStorageConfig fileStorageConfig;

    private static final int MAX_IMAGE_SIZE = 5 * 1024 * 1024; // 5MB
    private static final String[] ALLOWED_CONTENT_TYPES = {"image/jpeg", "image/png", "image/gif", "image/webp"};

    public String uploadProfilePicture(UserEntity user, MultipartFile file) {
        ProfileEntity profile = user.getProfile();

        if (profile.getProfilePicture() != null && profile.getProfilePicture().getImageName() != null) {
            removeOldProfilePicture(profile.getProfilePicture().getImageName());
        }
        String storedFile = storeProfilePicture(file);

        ProfilePicEntity profilePicture = ProfilePicEntity.builder()
                .profile(profile)
                .imageName(storedFile)
                .uploadedAt(LocalDateTime.now())
                .build();

        profile.setProfilePicture(profilePicture);
        profilePicture = profileRepository.save(profile).getProfilePicture();

        return "http://localhost:8080/api/profile_pictures/" + profilePicture.getProfilePicId();
    }

    public void removeOldProfilePicture(String imageName) {
        try {
            Path path = Paths.get(fileStorageConfig.getUploadPath() + "/" + imageName);
            if (!Files.exists(path)) {
                return;
            }
            Files.delete(path);
        } catch (Exception e) {
            System.out.println("Failed to delete profile picture: " + e.getMessage());
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not delete profile picture");
        }
    }

    public String storeProfilePicture(MultipartFile file) {
        validateFile(file);

        try {
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            Path filePath = fileStorageConfig.getUploadPath().resolve(fileName);
            //System.out.println(filePath);
            Files.write(filePath, file.getBytes());

            

            return fileName;
        } catch (IOException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
        }
    }

    @Transactional
    public void deleteProfilePicture(UserEntity user) {
        ProfileEntity profile = user.getProfile();
        String imageName = Optional.ofNullable(profile)
                .map(ProfileEntity::getProfilePicture)
                .map(ProfilePicEntity::getImageName)
                .orElseThrow(() -> new ResourceNotFoundException("Profile picture not found"));

        removeOldProfilePicture(imageName);

        ProfilePicEntity profilePicture = profile.getProfilePicture();
        profile.setProfilePicture(null);
        profileRepository.save(profile);

        profilePicRepository.delete(profilePicture);
    }

    private void validateFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "File is empty");
        }

        if (file.getSize() > MAX_IMAGE_SIZE) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "File size exceeds maximum allowed size of " + (MAX_IMAGE_SIZE / (1024 * 1024)) + "MB");
        }

        String contentType = file.getContentType();
        boolean isValidContentType = false;
        for (String allowedType : ALLOWED_CONTENT_TYPES) {
            if (allowedType.equals(contentType)) {
                isValidContentType = true;
                break;
            }
        }

        if (!isValidContentType) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "File type not allowed. Allowed types: JPEG, PNG, GIF, WEBP");
        }
    }

    public Resource getProfilePictureById(UUID profilePictureId) {
        String fileName = profilePicRepository.findById(profilePictureId)
                .orElseThrow()
                .getImageName();
        try {
            Path file = fileStorageConfig.getUploadPath().resolve(fileName);
            Resource resource = new UrlResource(file.toUri());
            if (resource.exists() || resource.isReadable()) {
                return resource;
            } else {
                throw new RuntimeException("Could not read file: " + fileName);
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("Could not read file: " + fileName, ex);
        }
    }
}