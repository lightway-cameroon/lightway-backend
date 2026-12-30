package cm.lightway.navigation_service.roadnetwork.infrastructure.api.responses;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlacesOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;
import cm.lightway.navigation_service.roadnetwork.domain.enums.PlaceType;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.UUID;

public record PlaceResponse(List<PlaceItem> places, boolean available) {

    public PlaceResponse {
        places = List.copyOf(places);
    }

    public static PlaceResponse from(SearchPlacesOutput output, GeoPoint nearOrNull) {
        return new PlaceResponse(output.places().stream()
                .map(place -> PlaceItem.from(place, nearOrNull))
                .toList(), output.available());
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PlaceItem(
            UUID id,
            String osmType,
            long osmId,
            String name,
            String address,
            PlaceType type,
            double latitude,
            double longitude,
            Double distanceM) {

        private static PlaceItem from(Place place, GeoPoint nearOrNull) {
            return new PlaceItem(
                    place.id(),
                    place.osmType(),
                    place.osmId(),
                    place.name(),
                    place.address(),
                    place.type(),
                    place.position().latitude(),
                    place.position().longitude(),
                    nearOrNull == null ? null : distanceMeters(nearOrNull, place.position()));
        }

        private static double distanceMeters(GeoPoint first, GeoPoint second) {
            double latitudeDelta = Math.toRadians(second.latitude() - first.latitude());
            double longitudeDelta = Math.toRadians(second.longitude() - first.longitude());
            double firstLatitude = Math.toRadians(first.latitude());
            double secondLatitude = Math.toRadians(second.latitude());
            double sinLatitude = Math.sin(latitudeDelta / 2);
            double sinLongitude = Math.sin(longitudeDelta / 2);
            double haversine = sinLatitude * sinLatitude
                    + Math.cos(firstLatitude) * Math.cos(secondLatitude) * sinLongitude * sinLongitude;
            return 2 * 6_371_000 * Math.asin(Math.sqrt(Math.min(1, haversine)));
        }
    }
}