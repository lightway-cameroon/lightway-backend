package cm.lightway.navigation_service.trip.domain.repositories;

import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TripRepository {
    Trip save(Trip trip);

    Optional<Trip> findById(UUID id);

    Optional<Trip> findByIdAndUserId(UUID id, UUID userId);

    Optional<Trip> findByClientTripIdAndUserId(UUID clientTripId, UUID userId);

    List<Trip> findByUserIdOrderByStartedAtDesc(UUID userId);

    TripSearchPage searchForAdministration(UUID userId, TripStatus status, int page, int size);

    record TripSearchPage(List<Trip> content, int page, int size,
                          long totalElements, int totalPages) {
        public TripSearchPage {
            content = List.copyOf(content);
        }
    }
}
