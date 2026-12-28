package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoadSegmentRepository {

    RoadSegment save(RoadSegment segment);

    List<RoadSegment> saveAll(List<RoadSegment> segments);

    Optional<RoadSegment> findById(UUID id);

    List<RoadSegment> findByZoneId(UUID zoneId);

    void deleteByZoneId(UUID zoneId);

    Optional<RoadSegment> findNearestWithin25Meters(GeoPoint point);
}
