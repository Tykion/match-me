package com.kood.match_me.recommendation;

import com.kood.match_me.user.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface RecommRepository extends JpaRepository<UserEntity, UUID> {
    @Query(value =
            "SELECT u.* FROM users u " +
                    "JOIN bio_data b ON u.user_id = b.user_id " +
                    "JOIN locations l ON u.user_id = l.user_id " +
                    "JOIN locations current_user_location ON current_user_location.user_id = :userId " +
                    "WHERE u.user_id != :userId " +

                    "AND u.profile_completed = true " +

                    "AND NOT EXISTS (SELECT 1 FROM dismissed_relationships d WHERE d.user_id = :userId AND d.dismissed_user_id = u.user_id) " +

                    "AND NOT EXISTS (SELECT 1 FROM dismissed_relationships d WHERE d.dismissed_user_id = u.user_id AND d.user_id = :userId ) " +

                    "AND NOT EXISTS (SELECT 1 FROM connections c " +
                    "WHERE ((c.requester_id = :userId AND c.receiver_id = u.user_id) " +
                    "OR (c.receiver_id = :userId AND c.requester_id = u.user_id)) " +
                    "AND c.status = 'PENDING') " +

                    "AND NOT EXISTS (SELECT 1 FROM connections c " +
                    "WHERE ((c.requester_id = :userId AND c.receiver_id = u.user_id) " +
                    "OR (c.receiver_id = :userId AND c.requester_id = u.user_id)) " +
                    "AND c.status = 'DISCONNECTED') " +

                    "AND (:relationshipPreference = 'ANY' OR :relationshipPreference = b.relationship_preference) " +
                    "AND (b.relationship_preference = 'ANY' OR b.relationship_preference = :relationshipPreference) " +

                    "AND (:genderPreference = 'ANY' OR b.gender = :genderPreference) " +
                    "AND (b.gender_preference = 'ANY' OR b.gender_preference = :gender) " +

                    "AND NOT EXISTS (SELECT 1 FROM connections c " +
                    "WHERE ((c.requester_id = :userId AND c.receiver_id = u.user_id) " +
                    "OR (c.receiver_id = :userId AND c.requester_id = u.user_id)) " +
                    "AND c.status = 'ACCEPTED') " +

                    "AND b.age BETWEEN :minAgePref AND :maxAgePref " +
                    "AND :age BETWEEN b.min_age_preference AND b.max_age_preference " +

                    "AND ST_DWithin(l.coordinates::geography, current_user_location.coordinates::geography, " +
                    "  LEAST(l.max_radius * 1000, current_user_location.max_radius * 1000)) " +
                    "ORDER BY ST_Distance(l.coordinates::geography, current_user_location.coordinates::geography)",
//                    "LIMIT 10",
                    nativeQuery = true
    )
    List<UserEntity> findMatches(
            @Param("userId") UUID userId,
            @Param("gender") String gender,
            @Param("genderPreference") String genderPreference,
            @Param("relationshipPreference") String relationshipPreference,
            @Param("age") Integer age,
            @Param("minAgePref") Integer minAgePreference,
            @Param("maxAgePref") Integer maxAgePreference
    );

    @Query(value =
            "SELECT u.* FROM users u " +
                    "WHERE u.user_id != :userId " +

                    "AND NOT EXISTS (SELECT 1 FROM dismissed_relationships d WHERE d.user_id = :userId AND d.dismissed_user_id = u.user_id) " +

                    "AND EXISTS (SELECT 1 FROM connections c " +
                    "WHERE c.receiver_id = :userId " +
                    "AND c.requester_id = u.user_id " +
                    "AND c.status = 'PENDING') " +

                    "AND NOT EXISTS (SELECT 1 FROM connections c " +
                    "WHERE ((c.requester_id = :userId AND c.receiver_id = u.user_id) " +
                    "OR (c.receiver_id = :userId AND c.requester_id = u.user_id)) " +
                    "AND c.status = 'ACCEPTED') ",
//                    "LIMIT 10",
                    nativeQuery = true
    )
    List<UserEntity> findPendingMatches(
            @Param("userId") UUID userId,
            @Param("gender") String gender,
            @Param("genderPreference") String genderPreference,
            @Param("relationshipPreference") String relationshipPreference,
            @Param("age") Integer age,
            @Param("minAgePref") Integer minAgePreference,
            @Param("maxAgePref") Integer maxAgePreference
    );

    @Modifying
    @Query("DELETE FROM RecommEntity r WHERE r.createdAt < :cutoffTime")
    void deleteByCreatedAtBefore(LocalDateTime cutoffTime);

}

    // debug query
//    @Query(
//            "SELECT u FROM UserEntity u " +
//                    "JOIN u.bio b " +
//                    "WHERE :gender = 'OTHER'"
////                    "WHERE b.gender = :gender"
//    )
//    List<UserEntity> findMatches(
//            @Param("gender") String gender,
//            @Param("genderPreference") String genderPreference
//    );
//}