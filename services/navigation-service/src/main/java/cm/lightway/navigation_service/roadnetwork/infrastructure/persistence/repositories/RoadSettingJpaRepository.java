package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadSettingModel;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadSettingJpaRepository extends JpaRepository<RoadSettingModel, String> {
}