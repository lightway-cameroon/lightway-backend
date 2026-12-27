package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSpeedOverrideModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface RoadSpeedOverrideJpaRepository extends JpaRepository<RoadSpeedOverrideModel, UUID> {

    List<RoadSpeedOverrideModel> findAllBySegmentId(UUID segmentId);

    List<RoadSpeedOverrideModel> findAllBySegmentIdAndActiveTrue(UUID segmentId);
}