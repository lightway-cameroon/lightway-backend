package cm.lightway.navigation_service.trip.domain.repositories;

import cm.lightway.navigation_service.trip.domain.entities.Trip;
import cm.lightway.navigation_service.trip.domain.enums.TripStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TripRepository extends JpaRepository<Trip, UUID> {
    Optional<Trip> findByClientTripIdAndUserId(UUID clientTripId, UUID userId);
    Optional<Trip> findByIdAndUserId(UUID id, UUID userId);
    List<Trip> findByUserIdOrderByStartedAtDesc(UUID userId);

    @Query("""
        select t from Trip t
        where (:userId is null or t.userId = :userId)
          and (:status is null or t.status = :status)
        order by t.startedAt desc
        """)
    Page<Trip> searchForAdministration(
        @Param("userId") UUID userId,
        @Param("status") TripStatus status,
        Pageable pageable);
}
