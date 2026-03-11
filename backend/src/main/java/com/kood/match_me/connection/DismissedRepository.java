package com.kood.match_me.connection;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface DismissedRepository extends JpaRepository<DismissedRelationship, UUID> {

}
