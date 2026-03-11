package com.kood.match_me.location;

import lombok.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LocationDto {
    private UUID locationId;
    private UUID userId;
    private double latitude;
    private double longitude;
    private Integer maxRadius;
    private LocalDateTime lastUpdated;
}