package com.kood.match_me.location;

import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class LocationDtoMapper {
    public LocationDto toDto(LocationEntity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Location entity cannot be null");
        }

        Point coordinates = entity.getCoordinates();
        if (coordinates == null) {
            throw new IllegalArgumentException("Coordinates cannot be null");
        }

        return LocationDto.builder()
                .locationId(entity.getLocationId())
                .userId(entity.getUser().getId())
                .latitude(coordinates.getY())
                .longitude(coordinates.getX())
                .lastUpdated(entity.getLastUpdated())
                .maxRadius(entity.getMaxRadius())
                .build();
    }
}