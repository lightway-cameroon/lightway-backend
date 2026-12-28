package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.lookupspeedlimits;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.util.List;

public record LookupSpeedLimitsInput(List<GeoPoint> points) {
}
