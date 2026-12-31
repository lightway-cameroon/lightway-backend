package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;

import java.util.List;

public interface UnreliableSegmentRepository {

    List<RoadSegment> findWithoutReliableLimit(RoadType roadType, int page, int size);

    long countWithoutReliableLimit(RoadType roadType);
}