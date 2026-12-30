package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.PlaceModel;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PlaceJpaRepository extends JpaRepository<PlaceModel, UUID> {

    Optional<PlaceModel> findByOsmTypeAndOsmId(String osmType, long osmId);

    List<PlaceModel> findAllByExpiresAtAfterAndNameContainingIgnoreCaseOrderByNameAsc(
            Instant now, String name, Pageable pageable);
}