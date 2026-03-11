package com.kood.match_me.location;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.kood.match_me.user.UserEntity;
import jakarta.persistence.*;
import lombok.*;
import org.locationtech.jts.geom.Point;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)  // Ensures compatibility
    @Column(name = "location_id", updatable = false, nullable = false)
    private UUID locationId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference
    private UserEntity user;

    @Column(columnDefinition = "geometry(Point,4326)")
    private Point coordinates;

    private int maxRadius;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    public void updateTimestamp() {
        lastUpdated = LocalDateTime.now();
    }
}
