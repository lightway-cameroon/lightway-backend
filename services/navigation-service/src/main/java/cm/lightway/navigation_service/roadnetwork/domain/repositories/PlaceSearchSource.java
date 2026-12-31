package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.util.List;

public interface PlaceSearchSource {

    List<Place> search(String text, GeoPoint nearOrNull);
}