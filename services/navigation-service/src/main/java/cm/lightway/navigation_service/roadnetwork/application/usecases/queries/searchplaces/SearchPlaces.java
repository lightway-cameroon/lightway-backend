package cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces;

import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidSearchTextException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.PlaceSearchUnavailableException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.PlaceRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.PlaceSearchSource;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

public final class SearchPlaces {

    private static final int MAX_RESULTS = 10;
    private static final String SOURCE_UNAVAILABLE = "SOURCE_INDISPONIBLE";

    private final PlaceSearchSource searchSource;
    private final PlaceRepository placeRepository;
    private final Clock clock;

    public SearchPlaces(PlaceSearchSource searchSource, PlaceRepository placeRepository, Clock clock) {
        this.searchSource = searchSource;
        this.placeRepository = placeRepository;
        this.clock = clock;
    }

    public SearchPlacesOutput execute(SearchPlacesInput input) {
        String text = input == null || input.text() == null ? "" : input.text().trim();
        if (text.length() < 3) {
            throw new InvalidSearchTextException("Le texte de recherche doit contenir au moins 3 caractères");
        }

        try {
            List<Place> found = searchSource.search(text, input.nearOrNull());
            return new SearchPlacesOutput(upsert(found, input.nearOrNull()), true, null);
        } catch (PlaceSearchUnavailableException exception) {
            Instant now = clock.instant();
            List<Place> cached = placeRepository.findValidByName(text, now, MAX_RESULTS).stream()
                    .filter(place -> place.expiresAt().isAfter(now))
                    .toList();
            return new SearchPlacesOutput(sortAndLimit(cached, input.nearOrNull()), false, SOURCE_UNAVAILABLE);
        }
    }

    private List<Place> upsert(List<Place> found, GeoPoint nearOrNull) {
        Map<String, Place> uniquePlaces = new LinkedHashMap<>();
        for (Place place : found) {
            uniquePlaces.putIfAbsent(place.osmType() + ":" + place.osmId(), place);
        }

        List<Place> selected = sortAndLimit(new ArrayList<>(uniquePlaces.values()), nearOrNull);
        List<Place> saved = new ArrayList<>(selected.size());
        for (Place place : selected) {
            UUID id = placeRepository.findByOsmKey(place.osmType(), place.osmId())
                    .map(Place::id)
                    .orElse(place.id());
            Place updated = new Place(
                    id,
                    place.osmType(),
                    place.osmId(),
                    place.name(),
                    place.address(),
                    place.type(),
                    place.position(),
                    place.loadedAt(),
                    place.expiresAt());
            saved.add(placeRepository.save(updated));
        }
        return List.copyOf(saved);
    }

    private static List<Place> sortAndLimit(List<Place> places, GeoPoint nearOrNull) {
        Comparator<Place> byName = Comparator
                .comparing((Place place) -> place.name().toLowerCase(Locale.ROOT))
                .thenComparing(Place::name);
        Comparator<Place> comparator = nearOrNull == null
                ? byName
                : Comparator.comparingDouble((Place place) -> distanceMeters(nearOrNull, place.position()))
                        .thenComparing(byName);
        return places.stream().sorted(comparator).limit(MAX_RESULTS).toList();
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