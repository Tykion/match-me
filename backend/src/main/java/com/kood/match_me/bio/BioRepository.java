package com.kood.match_me.bio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface BioRepository extends JpaRepository<Bio, UUID> {
    // Using user.userId to match the field in the UserEntity class
    Optional<Bio> findByUserId(UUID id);
}