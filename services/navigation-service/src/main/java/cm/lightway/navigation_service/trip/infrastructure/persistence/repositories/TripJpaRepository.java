package cm.lightway.navigation_service.trip.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import cm.lightway.navigation_service.trip.infrastructure.persistence.entities.TripModel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TripJpaRepository extends JpaRepository<TripModel, UUID> {
    Optional<TripModel> findByClientTripIdAndUserId(UUID clientTripId, UUID userId);

    Optional<TripModel> findByIdAndUserId(UUID id, UUID userId);

    List<TripModel> findByUserIdOrderByStartedAtDesc(UUID userId);

    @Query("""
        select t from TripModel t
        where (:userId is null or t.userId = :userId)
          and (:status is null or t.status = :status)
        order by t.startedAt desc
        """)
    Page<TripModel> searchForAdministration(
            @Param("userId") UUID userId,
            @Param("status") TripStatus status,
            Pageable pageable);
}
