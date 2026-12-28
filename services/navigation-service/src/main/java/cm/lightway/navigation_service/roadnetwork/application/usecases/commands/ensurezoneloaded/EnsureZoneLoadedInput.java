package cm.lightway.navigation_service.roadnetwork.application.usecases.commands.ensurezoneloaded;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

public record EnsureZoneLoadedInput(GeoPoint point) {
}
