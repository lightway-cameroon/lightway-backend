package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SpeedOverrideRepository {

    RoadSpeedOverride save(RoadSpeedOverride override);

    Optional<RoadSpeedOverride> findById(UUID id);

    List<RoadSpeedOverride> findBySegmentId(UUID segmentId);

    List<RoadSpeedOverride> findActiveBySegmentId(UUID segmentId);
}