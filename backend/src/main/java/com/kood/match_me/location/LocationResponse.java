package com.kood.match_me.location;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class LocationResponse {
    private double longitude;
    private double latitude;

    public static LocationResponse fromLocation(LocationEntity location) {
        return new LocationResponse(
                location.getCoordinates().getX(),
                location.getCoordinates().getY()
        );
    }
}
