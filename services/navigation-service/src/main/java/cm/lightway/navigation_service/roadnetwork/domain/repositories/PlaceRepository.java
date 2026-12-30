package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.Place;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface PlaceRepository {

    Place save(Place place);

    Optional<Place> findByOsmKey(String osmType, long osmId);

    List<Place> findValidByName(String text, Instant now, int limit);
}