package cm.lightway.navigation_service.roadnetwork.application;

import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlaces;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlacesInput;
import cm.lightway.navigation_service.roadnetwork.application.usecases.queries.searchplaces.SearchPlacesOutput;
import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;
import cm.lightway.navigation_service.roadnetwork.domain.enums.PlaceType;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.InvalidSearchTextException;
import cm.lightway.navigation_service.roadnetwork.domain.exceptions.PlaceSearchUnavailableException;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.PlaceRepository;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.PlaceSearchSource;
import cm.lightway.navigation_service.shared.domain.entities.GeoPoint;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchPlacesTest {

    private static final Instant NOW = Instant.parse("2026-12-30T00:00:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final GeoPoint ORIGIN = GeoPoint.of(3.848, 11.502);

    @Test
    void acceptsThreeCharactersAndRejectsShorterSearchText() {
        InMemoryPlaceRepository repository = new InMemoryPlaceRepository();
        PlaceSearchSource source = (text, near) -> {
            assertEquals("abc", text);
            return List.of();
        };

        SearchPlacesOutput result = new SearchPlaces(source, repository, CLOCK)
                .execute(new SearchPlacesInput(" abc ", null));

        assertTrue(result.available());
        assertTrue(result.places().isEmpty());
        assertThrows(InvalidSearchTextException.class,
                () -> new SearchPlaces(source, repository, CLOCK).execute(new SearchPlacesInput("ab", null)));
    }

    @Test
    void returnsAtMostTenResults() {
        List<Place> places = new ArrayList<>();
        for (int index = 0; index < 12; index++) {
            places.add(place(index + 1, "Lieu " + index, GeoPoint.of(3.8, 11.5)));
        }
        InMemoryPlaceRepository repository = new InMemoryPlaceRepository();

        SearchPlacesOutput result = new SearchPlaces((text, near) -> places, repository, CLOCK)
                .execute(new SearchPlacesInput("Lieu", null));

        assertEquals(10, result.places().size());
    }

    @Test
    void sortsResultsByDistanceWhenPositionIsProvided() {
        Place farther = place(2, "Alpha", GeoPoint.of(3.85, 11.502));
        Place closer = place(1, "Zulu", GeoPoint.of(3.8481, 11.502));
        InMemoryPlaceRepository repository = new InMemoryPlaceRepository();

        SearchPlacesOutput result = new SearchPlaces((text, near) -> List.of(farther, closer), repository, CLOCK)
                .execute(new SearchPlacesInput("lieu", ORIGIN));

        assertEquals(List.of(closer, farther), result.places());
    }

    @Test
    void upsertsMatchingOsmKeyAndKeepsTheCachedId() {
        InMemoryPlaceRepository repository = new InMemoryPlaceRepository();
        Place cached = place(12, "Ancien nom", GeoPoint.of(3.85, 11.50));
        Place refreshed = new Place(
                UUID.randomUUID(),
                "node",
                12,
                "Nouveau nom",
                "Adresse",
                PlaceType.ENTREPRISE,
                GeoPoint.of(3.85, 11.50),
                NOW,
                NOW.plusSeconds(120));
        repository.save(cached);

        SearchPlacesOutput result = new SearchPlaces((text, near) -> List.of(refreshed), repository, CLOCK)
                .execute(new SearchPlacesInput("nouveau", null));

        assertEquals(cached.id(), result.places().getFirst().id());
        assertEquals("Nouveau nom", result.places().getFirst().name());
        assertEquals(1, repository.places.size());
    }

    @Test
    void returnsUnavailableAndNoPlacesWhenSourceFailsWithoutCache() {
        PlaceSearchSource source = (text, near) -> {
            throw new PlaceSearchUnavailableException("Overpass indisponible");
        };

        SearchPlacesOutput result = new SearchPlaces(source, new InMemoryPlaceRepository(), CLOCK)
                .execute(new SearchPlacesInput("lieu", null));

        assertTrue(result.places().isEmpty());
        assertFalse(result.available());
        assertEquals("SOURCE_INDISPONIBLE", result.reason());
    }

    @Test
    void reusesValidCachedPlacesWhenSourceFails() {
        InMemoryPlaceRepository repository = new InMemoryPlaceRepository();
        Place cached = place(7, "Hôpital central", GeoPoint.of(3.85, 11.50));
        repository.save(cached);
        PlaceSearchSource source = (text, near) -> {
            throw new PlaceSearchUnavailableException("Overpass indisponible");
        };

        SearchPlacesOutput result = new SearchPlaces(source, repository, CLOCK)
                .execute(new SearchPlacesInput("hôpital", null));

        assertEquals(List.of(cached), result.places());
        assertFalse(result.available());
        assertEquals("SOURCE_INDISPONIBLE", result.reason());
    }

    private static Place place(long osmId, String name, GeoPoint position) {
        return new Place(
                UUID.nameUUIDFromBytes(("place-" + osmId).getBytes()),
                "node",
                osmId,
                name,
                null,
                PlaceType.AUTRE,
                position,
                NOW.minusSeconds(1),
                NOW.plusSeconds(60));
    }

    private static final class InMemoryPlaceRepository implements PlaceRepository {

        private final List<Place> places = new ArrayList<>();

        @Override
        public Place save(Place place) {
            places.removeIf(existing -> existing.osmType().equals(place.osmType()) && existing.osmId() == place.osmId());
            places.add(place);
            return place;
        }

        @Override
        public Optional<Place> findByOsmKey(String osmType, long osmId) {
            return places.stream()
                    .filter(place -> place.osmType().equals(osmType) && place.osmId() == osmId)
                    .findFirst();
        }

        @Override
        public List<Place> findValidByName(String text, Instant now, int limit) {
            return places.stream()
                    .filter(place -> place.expiresAt().isAfter(now))
                    .filter(place -> place.name().toLowerCase().contains(text.toLowerCase()))
                    .limit(limit)
                    .toList();
        }
    }
}