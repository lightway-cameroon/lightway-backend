package cm.lightway.navigation_service.trip.domain.repositories;

import cm.lightway.navigation_service.trip.domain.entities.SavedDestination;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SavedDestinationRepository {
    SavedDestination save(SavedDestination destination);

    List<SavedDestination> findByUserIdOrderByAddedAtDesc(UUID userId);

    Optional<SavedDestination> findByIdAndUserId(UUID id, UUID userId);

    long countByUserId(UUID userId);

    void delete(SavedDestination destination);
}
