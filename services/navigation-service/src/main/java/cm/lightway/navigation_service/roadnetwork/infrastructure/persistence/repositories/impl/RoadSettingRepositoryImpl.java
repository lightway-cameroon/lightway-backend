package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.impl;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSetting;
import cm.lightway.navigation_service.roadnetwork.domain.repositories.RoadSettingRepository;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSettingModel;
import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories.RoadSettingJpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class RoadSettingRepositoryImpl implements RoadSettingRepository {

    private final RoadSettingJpaRepository jpaRepository;

    public RoadSettingRepositoryImpl(RoadSettingJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public RoadSetting save(RoadSetting setting) {
        return jpaRepository.save(new RoadSettingModel(setting)).toDomain();
    }

    @Override
    public Optional<RoadSetting> findByKey(String key) {
        return jpaRepository.findById(key).map(RoadSettingModel::toDomain);
    }

    @Override
    public List<RoadSetting> findAll() {
        return jpaRepository.findAll().stream().map(RoadSettingModel::toDomain).toList();
    }
}
