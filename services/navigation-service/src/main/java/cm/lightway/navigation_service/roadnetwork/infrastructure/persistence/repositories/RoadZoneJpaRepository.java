package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadZoneModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RoadZoneJpaRepository extends JpaRepository<RoadZoneModel, UUID> {

    Optional<RoadZoneModel> findByLatIndexAndLonIndex(int latIndex, int lonIndex);
}