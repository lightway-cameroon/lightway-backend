package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

import java.util.List;
import java.util.Optional;

public interface DefaultLimitRepository {

    RoadDefaultLimit save(RoadDefaultLimit limit);

    Optional<RoadDefaultLimit> findByRoadType(RoadType roadType);

    List<RoadDefaultLimit> findAll();
}