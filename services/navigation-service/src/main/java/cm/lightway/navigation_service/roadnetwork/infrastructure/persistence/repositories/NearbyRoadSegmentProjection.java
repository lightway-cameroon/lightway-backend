package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories;

import java.util.UUID;

public interface NearbyRoadSegmentProjection {

    UUID getId();

    double getDistanceM();
}