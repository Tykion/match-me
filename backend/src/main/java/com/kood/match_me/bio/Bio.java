package com.kood.match_me.bio;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.kood.match_me.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;

import java.util.*;

@Data
@Entity
@Builder
@AllArgsConstructor
@RequiredArgsConstructor
@Table(name = "bio_data")
public class Bio {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private UserEntity user;

    @Column(nullable = false)
    private String gender;

    @Column(name = "gender_preference", nullable = false)
    private String genderPreference;

    @Column(nullable = false)
    private Integer age;

    private Integer minAgePreference;
    private Integer maxAgePreference;

    @Column(name = "relationship_preference", nullable = false)
    private String relationshipPreference;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
            name = "user_interests",
            joinColumns = @JoinColumn(name = "bio_id"),
            indexes = @Index(name = "idx_user_interests", columnList = "interest")
    )
    @Column(name = "interest")
    private Set<String> interests = new HashSet<>();
}