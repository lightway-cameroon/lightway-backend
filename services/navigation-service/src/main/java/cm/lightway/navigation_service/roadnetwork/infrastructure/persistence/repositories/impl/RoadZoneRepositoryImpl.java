package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.impl;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadZone;
import cm.lightway.navigation_service.roadnetwork.domain.entities.ZoneKey;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadZoneRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadZoneModel;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.RoadZoneJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class RoadZoneRepositoryImpl implements RoadZoneRepository {

    private final RoadZoneJpaRepository jpaRepository;

    public RoadZoneRepositoryImpl(RoadZoneJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RoadZone save(RoadZone zone) {
        return jpaRepository.save(new RoadZoneModel(zone)).toDomain();
    }

    @Override
    public Optional<RoadZone> findById(UUID id) {
        return jpaRepository.findById(id).map(RoadZoneModel::toDomain);
    }

    @Override
    public Optional<RoadZone> findByKey(ZoneKey key) {
        return jpaRepository.findByLatIndexAndLonIndex(key.latIndex(), key.lonIndex())
                .map(RoadZoneModel::toDomain);
    }

    @Override
    public List<RoadZone> findAll() {
        return jpaRepository.findAll().stream().map(RoadZoneModel::toDomain).toList();
    }
}
