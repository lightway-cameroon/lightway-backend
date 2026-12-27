package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.impl;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSpeedOverride;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.SpeedOverrideRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSpeedOverrideModel;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.RoadSpeedOverrideJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SpeedOverrideRepositoryImpl implements SpeedOverrideRepository {

    private final RoadSpeedOverrideJpaRepository jpaRepository;

    public SpeedOverrideRepositoryImpl(RoadSpeedOverrideJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RoadSpeedOverride save(RoadSpeedOverride override) {
        return jpaRepository.save(new RoadSpeedOverrideModel(override)).toDomain();
    }

    @Override
    public Optional<RoadSpeedOverride> findById(UUID id) {
        return jpaRepository.findById(id).map(RoadSpeedOverrideModel::toDomain);
    }

    @Override
    public List<RoadSpeedOverride> findBySegmentId(UUID segmentId) {
        return jpaRepository.findAllBySegmentId(segmentId).stream().map(RoadSpeedOverrideModel::toDomain).toList();
    }

    @Override
    public List<RoadSpeedOverride> findActiveBySegmentId(UUID segmentId) {
        return jpaRepository.findAllBySegmentIdAndActiveTrue(segmentId).stream()
                .map(RoadSpeedOverrideModel::toDomain)
                .toList();
    }
}
