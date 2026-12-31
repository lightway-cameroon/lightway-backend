package cm.lightway.navigation_service.trip.infrastructure.services;

import cm.lightway.navigation_service.shared.application.TripPositionsLookup;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import cm.lightway.navigation_service.trip.domain.repositories.TripPointRepository;
import cm.lightway.navigation_service.trip.domain.repositories.TripRepository;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TripPositionsLookupImpl implements TripPositionsLookup {

    private static final int PAGE_SIZE = 1000;

    private final TripRepository trips;
    private final TripPointRepository points;

    public TripPositionsLookupImpl(TripRepository trips, TripPointRepository points) {
        this.trips = trips;
        this.points = points;
    }

    @Override
    public Optional<TripSnapshot> findTrip(UUID tripId) {
        return trips.findById(tripId).map(trip -> new TripSnapshot(
                trip.getId(),
                trip.getUserId(),
                trip.getStatus().name(),
                trip.getStartedAt(),
                trip.getEndedAt()
        ));
    }

    @Override
    public List<TripPosition> positions(UUID tripId) {
        List<TripPosition> all = new ArrayList<>();
        int page = 0;
        while (true) {
            var batch = points.findByTripIdOrderBySeqAsc(tripId, page, PAGE_SIZE);
            if (batch.isEmpty()) {
                break;
            }
            batch.forEach(point -> all.add(new TripPosition(
                    point.seq(),
                    point.recordedAt(),
                    point.latitude(),
                    point.longitude(),
                    point.speedKmh(),
                    point.accuracyM(),
                    point.headingDeg(),
                    point.extras()
            )));
            if (batch.size() < PAGE_SIZE) {
                break;
            }
            page++;
        }
        return List.copyOf(all);
    }

    @Override
    public List<UUID> endedTripIds() {
        List<UUID> ids = new ArrayList<>();
        int page = 0;
        while (true) {
            var result = trips.searchForAdministration(null, TripStatus.TERMINE, page, PAGE_SIZE);
            result.content().forEach(trip -> ids.add(trip.getId()));
            if (page + 1 >= result.totalPages() || result.content().isEmpty()) {
                break;
            }
            page++;
        }
        return List.copyOf(ids);
    }
}
