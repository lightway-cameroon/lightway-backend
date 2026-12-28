package cm.lightway.navigation_service.trip.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.trip.infrastructure.persistence.entities.SavedDestinationModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SavedDestinationJpaRepository extends JpaRepository<SavedDestinationModel, UUID> {
    List<SavedDestinationModel> findByUserIdOrderByAddedAtDesc(UUID userId);

    Optional<SavedDestinationModel> findByIdAndUserId(UUID id, UUID userId);

    long countByUserId(UUID userId);
}
