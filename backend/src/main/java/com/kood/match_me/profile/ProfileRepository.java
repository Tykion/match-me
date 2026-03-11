package com.kood.match_me.profile;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProfileRepository extends JpaRepository<ProfileEntity, UUID> {

    Optional<ProfileEntity> findByUser_Id(UUID userId);

    boolean existsByUser_Id(UUID userId);

    void deleteByUser_Id(UUID userId);
}
