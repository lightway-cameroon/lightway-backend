package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import cm.lightway.navigation_service.roadnetwork.domain.entities.SpeedLimitBatch;

import java.util.List;

public interface SpeedLimitResolver {

    SpeedLimitBatch resolve(List<GeoPoint> points);
}
