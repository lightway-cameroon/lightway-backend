package cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.roadnetwork.infrastructure.persistence.entities.RoadDefaultLimitModel;
import cm.lightway.navigation_service.roadnetwork.domain.enums.RoadType;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoadDefaultLimitJpaRepository extends JpaRepository<RoadDefaultLimitModel, RoadType> {
}