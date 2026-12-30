package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSpeedOverrideModel;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoadSpeedOverrideJpaRepository extends JpaRepository<RoadSpeedOverrideModel, UUID> {

    List<RoadSpeedOverrideModel> findAllBySegmentId(UUID segmentId);

    Optional<RoadSpeedOverrideModel> findFirstBySegmentIdAndActiveTrueOrderByCreatedAtDescIdAsc(UUID segmentId);

    @Query("select override from RoadSpeedOverrideModel override "
            + "where (:active is null or override.active = :active) "
            + "order by override.createdAt desc, override.id")
    List<RoadSpeedOverrideModel> findAllFiltered(@Param("active") Boolean active, Pageable pageable);

    @Query("select count(override) from RoadSpeedOverrideModel override "
            + "where (:active is null or override.active = :active)")
    long countFiltered(@Param("active") Boolean active);
}