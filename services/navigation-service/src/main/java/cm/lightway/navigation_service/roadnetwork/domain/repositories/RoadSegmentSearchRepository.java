package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegmentMatch;
import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegmentSearchPage;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.util.List;

public interface RoadSegmentSearchRepository {

    List<RoadSegmentMatch> findNearestWithin25Meters(GeoPoint point, int limit);

    RoadSegmentSearchPage searchByName(String normalizedName, RoadType roadType, int page, int size);
}