package cm.lightway.navigation_service.trip.domain.repositories;

import cm.lightway.navigation_service.trip.domain.entities.TripPoint;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TripPointRepository {
    TripPoint save(TripPoint point);

    boolean existsByTripIdAndSeq(UUID tripId, int seq);

    List<TripPoint> findByTripIdOrderBySeqAsc(UUID tripId, int page, int size);

    long deleteByRecordedAtBefore(Instant cutoff);
}
