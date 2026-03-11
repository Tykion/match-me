package com.kood.match_me.location;

import org.locationtech.jts.geom.Polygon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface LocationRepository extends JpaRepository<LocationEntity, UUID> {

    Optional<LocationEntity> findByUser_Id(UUID userId);

    @Query(value = "SELECT * FROM locations l WHERE ST_Within(l.coordinates, ST_GeomFromText(:#{#filterArea.toText()}, 4326))", nativeQuery = true)
    List<LocationEntity> findWithinArea(@Param("filterArea") Polygon filterArea);


}