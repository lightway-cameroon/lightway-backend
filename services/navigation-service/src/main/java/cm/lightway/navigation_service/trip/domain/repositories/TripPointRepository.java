package cm.lightway.navigation_service.trip.domain.repositories;

import cm.lightway.navigation_service.trip.domain.entities.TripPoint;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.UUID;

public interface TripPointRepository extends JpaRepository<TripPoint, UUID> {
    boolean existsByTripIdAndSeq(UUID tripId, int seq);
    Page<TripPoint> findByTripIdOrderBySeqAsc(UUID tripId, Pageable pageable);
    long deleteByRecordedAtBefore(Instant cutoff);
}
