package com.kood.match_me.location;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/locations")
public class LocationController {
    private final LocationServices locationServices;
    private final GeometryFactory geometryFactory;

    @PutMapping("/{userId}")
    public ResponseEntity<LocationDto> updateLocation(
            @PathVariable UUID userId,
            @RequestBody LocationUpdateRequest request
    ) {
        Point newCoordinates = geometryFactory.createPoint(
                new org.locationtech.jts.geom.Coordinate(request.getLongitude(), request.getLatitude())
        );

        return ResponseEntity.ok(locationServices.updateLocation(userId, newCoordinates));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<LocationDto> getUserLocation(@PathVariable UUID userId) {
        LocationDto location = locationServices.getUserLocation(userId);
        return location != null
                ? ResponseEntity.ok(location)
                : ResponseEntity.notFound().build();
    }
}