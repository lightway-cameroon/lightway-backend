package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSegment;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.ZoneRefreshFailedException;

import java.util.List;

public interface RoadDataSource {

    List<RoadSegment> fetchSegments(ZoneKey zoneKey) throws ZoneRefreshFailedException;
}