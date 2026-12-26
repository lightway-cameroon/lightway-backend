package cm.lightway.navigation_service.shared.application;

import cm.lightway.navigation_service.shared.domain.GeoPoint;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;

import java.util.List;

public interface SpeedLimitLookup {

    int MAX_BATCH = 500;

    SpeedLimitBatch lookup(List<GeoPoint> points);
}
