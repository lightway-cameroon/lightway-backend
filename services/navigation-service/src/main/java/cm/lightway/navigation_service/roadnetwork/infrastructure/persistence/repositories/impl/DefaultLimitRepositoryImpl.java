package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.impl;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadDefaultLimit;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.DefaultLimitRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadDefaultLimitModel;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.RoadDefaultLimitJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class DefaultLimitRepositoryImpl implements DefaultLimitRepository {

    private final RoadDefaultLimitJpaRepository jpaRepository;

    public DefaultLimitRepositoryImpl(RoadDefaultLimitJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RoadDefaultLimit save(RoadDefaultLimit limit) {
        return jpaRepository.save(new RoadDefaultLimitModel(limit)).toDomain();
    }

    @Override
    public Optional<RoadDefaultLimit> findByRoadType(RoadType roadType) {
        return jpaRepository.findById(roadType).map(RoadDefaultLimitModel::toDomain);
    }

    @Override
    public List<RoadDefaultLimit> findAll() {
        return jpaRepository.findAll().stream().map(RoadDefaultLimitModel::toDomain).toList();
    }
}
