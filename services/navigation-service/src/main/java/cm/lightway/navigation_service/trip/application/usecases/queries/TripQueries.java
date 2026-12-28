package cm.lightway.navigation_service.trip.application.usecases.queries;

import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.entities.TripPoint;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import cm.lightway.navigation_service.trip.domain.exceptions.TripNotFoundException;
import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

public class TripQueries {
    private final TripRepository trips;
    private final TripPointRepository points;

    public TripQueries(TripRepository trips, TripPointRepository points) {
        this.trips = trips;
        this.points = points;
    }

    @Transactional(readOnly = true)
    public Trip requireOwned(UUID userId, UUID tripId) {
        return trips.findByIdAndUserId(tripId, userId)
                .orElseThrow(TripNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public List<Trip> history(UUID userId) {
        return trips.findByUserIdOrderByStartedAtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<TripPoint> points(UUID userId, UUID tripId, int page, int size) {
        requireOwned(userId, tripId);
        return points.findByTripIdOrderBySeqAsc(tripId, Math.max(page, 0), size);
    }

    @Transactional(readOnly = true)
    public Trip requireForAdministration(UUID tripId) {
        return trips.findById(tripId).orElseThrow(TripNotFoundException::new);
    }

    @Transactional(readOnly = true)
    public TripRepository.TripSearchPage searchForAdministration(
            UUID userId, TripStatus status, int page, int size) {
        return trips.searchForAdministration(userId, status, page, size);
    }
}
