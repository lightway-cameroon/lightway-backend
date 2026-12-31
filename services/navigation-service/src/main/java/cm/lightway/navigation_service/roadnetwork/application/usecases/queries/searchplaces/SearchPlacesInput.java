package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces;

import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

public record SearchPlacesInput(String text, GeoPoint nearOrNull) {
}