package com.kood.match_me.location;

import com.kood.match_me.exception.FieldMissingException;
import com.kood.match_me.exception.ResourceNotFoundException;
import com.kood.match_me.user.UserEntity;
import com.kood.match_me.user.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.locationtech.jts.geom.Coordinate;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LocationServices {
    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final LocationDtoMapper locationDtoMapper;
    private final GeometryFactory geometryFactory;

    @Transactional
    public void updateLocation(UserEntity user, LocationUpdateRequest request) {

        if ((request.getLongitude() == null || request.getLatitude() == null) && request.getMaxRadius() == null) {
            throw new FieldMissingException();
        }

        LocationEntity location = user.getLocation();
        if (location == null) {
            location = new LocationEntity();
            location.setUser(user);
            user.setLocation(location);
        }

        if (request.getLongitude() != null && request.getLatitude() != null) {
            Point point = geometryFactory.createPoint(
                    new Coordinate(request.getLongitude(), request.getLatitude()));
            location.setCoordinates(point);
        }

        if (request.getMaxRadius() != null) {
            location.setMaxRadius(request.getMaxRadius());
        }

        userRepository.save(user);
    }

    @Transactional
    public LocationDto updateLocation(UUID userId, Point newCoordinates) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found with ID: " + userId));

        LocationEntity location = locationRepository.findByUser_Id(userId)
                .orElse(LocationEntity.builder()
                        .user(user)
                        .build());

        location.setCoordinates(newCoordinates);
        user.setLocation(location);

        return locationDtoMapper.toDto(locationRepository.save(location));
    }

    public LocationEntity getUserLocation(UserEntity user) {
        return Optional.ofNullable(user.getLocation()).orElseThrow(() ->
                new ResourceNotFoundException("Location"));
    }

    @Transactional(readOnly = true)
    public LocationDto getUserLocation(UUID userId) {
        return locationRepository.findByUser_Id(userId)
                .map(locationDtoMapper::toDto)
                .orElse(null);
    }

    public void updateUserMaxRadius(UserEntity user, Integer maxRadius) {
        LocationEntity location = user.getLocation();
        if (location == null) {
            location = new LocationEntity();
            location.setUser(user);
            user.setLocation(location);
        }
        location.setMaxRadius(maxRadius);
        userRepository.save(user);
    }
}