package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.RecomputeJobModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RecomputeJobJpaRepository extends JpaRepository<RecomputeJobModel, UUID> {
}
