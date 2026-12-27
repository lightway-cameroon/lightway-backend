package cm.lightway.navigation_service.roadnetwork.domain.repositories;

import cm.lightway.navigation_service.roadnetwork.domain.entities.RoadSetting;

import java.util.List;
import java.util.Optional;

public interface RoadSettingRepository {

    RoadSetting save(RoadSetting setting);

    Optional<RoadSetting> findByKey(String key);

    List<RoadSetting> findAll();
}