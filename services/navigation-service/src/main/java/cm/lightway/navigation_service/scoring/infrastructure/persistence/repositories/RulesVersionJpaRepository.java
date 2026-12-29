package cm.lightway.navigation_service.scoring.infrastructure.persistence.repositories;

import cm.lightway.navigation_service.scoring.domain.enums.RulesVersionStatus;
import cm.lightway.navigation_service.scoring.infrastructure.persistence.entities.RulesVersionModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RulesVersionJpaRepository extends JpaRepository<RulesVersionModel, UUID> {
    Optional<RulesVersionModel> findFirstByStatus(RulesVersionStatus status);
}
