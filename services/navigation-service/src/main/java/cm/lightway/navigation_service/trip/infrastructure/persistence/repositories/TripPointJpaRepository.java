package cm.lightway.navigation_service.trip.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.trip.infrastructure.persistence.entities.TripPointModel;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public interface TripPointJpaRepository extends JpaRepository<TripPointModel, UUID> {
    boolean existsByTrip_IdAndSeq(UUID tripId, int seq);

    List<TripPointModel> findByTrip_IdOrderBySeqAsc(UUID tripId, Pageable pageable);

    long deleteByRecordedAtBefore(Instant cutoff);
}
