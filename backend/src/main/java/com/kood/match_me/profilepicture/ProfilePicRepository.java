package com.kood.match_me.profilepicture;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
import java.util.UUID;
import java.util.List;

@Repository
public interface ProfilePicRepository extends JpaRepository<ProfilePicEntity, UUID> {
    List<ProfilePicEntity> findByProfileProfileId(UUID profileId);
    Optional<ProfilePicEntity> findTopByProfileProfileIdOrderByUploadedAtDesc(UUID profileId);
    void deleteByProfileProfileId(UUID profileId);
}