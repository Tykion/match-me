package com.kood.match_me.location;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LocationUpdateRequest {
    private Double latitude;
    private Double longitude;
    private Integer maxRadius;
}