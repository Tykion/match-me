package com.kood.match_me.profile;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ProfileService {

    private final ProfileRepository profileRepository;

    @Autowired
    public ProfileService(ProfileRepository profileRepository) {
        this.profileRepository = profileRepository;
    }

    public List<ProfileDto> getAllProfiles() {
        return profileRepository.findAll().stream()
                .map(ProfileDto::fromEntity)
                .collect(Collectors.toList());
    }

    public Optional<ProfileDto> getProfileById(UUID profileId) {
        return profileRepository.findById(profileId)
                .map(ProfileDto::fromEntity);
    }

    public Optional<ProfileDto> getProfileByUserId(UUID userId) {
        return profileRepository.findByUser_Id(userId)
                .map(ProfileDto::fromEntity);
    }

    @Transactional
    public ProfileDto createProfile(ProfileDto profileDto) {
        ProfileEntity entity = profileDto.toEntity();
        ProfileEntity savedEntity = profileRepository.save(entity);
        return ProfileDto.fromEntity(savedEntity);
    }

    @Transactional
    public Optional<ProfileDto> updateProfile(UUID id, ProfileDto profileDto) {
        return profileRepository.findById(id)
                .map(existingEntity -> {
                    existingEntity.setFirstName(profileDto.getFirstName());
                    existingEntity.setLastName(profileDto.getLastName());
                    existingEntity.setAboutMe(profileDto.getAboutMe());
//                    existingEntity.setPreferences(profileDto.getPreferences());
                    return ProfileDto.fromEntity(profileRepository.save(existingEntity));
                });
    }

    @Transactional
    public boolean deleteProfile(UUID id) {
        if (profileRepository.existsById(id)) {
            profileRepository.deleteById(id);
            return true;
        }
        return false;
    }

    @Transactional
    public boolean updateProfilePictureStatus(UUID id, boolean hasProfilePicture) {
        return profileRepository.findById(id)
                .map(entity -> {
                    entity.setHasProfilePicture(hasProfilePicture);
                    if (hasProfilePicture) {
                        entity.setProfilePictureLastUpdated(LocalDateTime.now());
                    }
                    profileRepository.save(entity);
                    return true;
                })
                .orElse(false);
    }
}
